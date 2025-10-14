package com.foodpe.backend.service;

import com.foodpe.backend.dto.QRCodeRequestDTO;
import com.foodpe.backend.dto.QRCodeResponseDTO;
import com.foodpe.backend.dto.QRVerificationRequestDTO;
import com.foodpe.backend.dto.QRVerificationResponseDTO;
import com.foodpe.backend.exception.ResourceNotFoundException;
import com.foodpe.backend.model.*;
import com.foodpe.backend.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Optional;
import java.util.Random;

@Service
public class QRCodeService {

    private final SubscriptionRepository subscriptionRepository;
    private final OrderRepository orderRepository;
    private final RestaurantRepository restaurantRepository;
    private final UserRepository userRepository;

    @Autowired
    public QRCodeService(SubscriptionRepository subscriptionRepository, OrderRepository orderRepository,
                         RestaurantRepository restaurantRepository, UserRepository userRepository) {
        this.subscriptionRepository = subscriptionRepository;
        this.orderRepository = orderRepository;
        this.restaurantRepository = restaurantRepository;
        this.userRepository = userRepository;
    }

    /**
     * Determines the current meal type based on the time of day.
     */
    private MealType getCurrentMealType() {
        LocalTime now = LocalTime.now();
        if (now.isAfter(LocalTime.of(6, 0)) && now.isBefore(LocalTime.of(11, 0))) {
            return MealType.BREAKFAST;
        } else if (now.isAfter(LocalTime.of(11, 0)) && now.isBefore(LocalTime.of(16, 0))) {
            return MealType.LUNCH;
        } else {
            return MealType.DINNER;
        }
    }

    /**
     * Generates QR code data for customer to show at restaurant.
     */
    @Transactional
    public QRCodeResponseDTO generateQRCode(QRCodeRequestDTO request) {
        // 1. Validate subscription and user ownership
        Subscription subscription = subscriptionRepository.findById(request.getSubscriptionId())
                .orElseThrow(() -> new ResourceNotFoundException("Subscription not found with ID: " + request.getSubscriptionId()));

        if (!subscription.getUser().getId().equals(request.getUserId())) {
            throw new IllegalStateException("Subscription does not belong to this user.");
        }

        // 2. Validate Restaurant 
        Restaurant restaurant = restaurantRepository.findById(request.getRestaurantId())
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found with ID: " + request.getRestaurantId()));

        // 3. Check Subscription Status and Meal Count
        if (subscription.getStatus() != SubscriptionStatus.ACTIVE) {
            throw new IllegalStateException("Subscription is not active.");
        }
        if (subscription.getRemainingMeals() <= 0) {
            throw new IllegalStateException("No remaining meals in subscription.");
        }

        // 4. Determine current meal type
        MealType mealType = getCurrentMealType();

        // 5. Check if already redeemed today for this meal type
        LocalDateTime startOfDay = LocalDate.now().atStartOfDay();
        LocalDateTime endOfDay = LocalDate.now().atTime(LocalTime.MAX);
        
        // We look for a completed order for this meal type today
        boolean alreadyRedeemed = orderRepository.findBySubscriptionAndOrderTimeBetween(
                subscription, startOfDay, endOfDay)
                .stream()
                .anyMatch(o -> o.getMealType() == mealType && o.getStatus() == OrderStatus.COMPLETED);

        if (alreadyRedeemed) {
            throw new IllegalStateException("You have already redeemed " + mealType + " today with this subscription.");
        }

        // 6. Create pending order
        Order order = new Order();
        order.setUser(subscription.getUser());
        order.setRestaurant(restaurant); 
        order.setSubscription(subscription);
        order.setMealType(mealType);
        order.setOrderTime(LocalDateTime.now());
        order.setStatus(OrderStatus.PENDING);
        order.setTotalAmount(java.math.BigDecimal.ZERO);
        order.setPaid(true);
        order.setPaymentMethod("SUBSCRIPTION");
        
        Order savedOrder = orderRepository.save(order);

        // 7. Generate QR code data
        String qrData = generateQRData(savedOrder);
        String verificationCode = generateVerificationCode(savedOrder.getId());
        LocalDateTime expirationTime = LocalDateTime.now().plusMinutes(15);

        return new QRCodeResponseDTO(
                savedOrder.getId(),
                subscription.getId(),
                restaurant.getId(),
                restaurant.getName(),
                qrData,
                verificationCode,
                mealType.name(),
                expirationTime, 
                "Show this QR code to restaurant staff"
        );
    }

    /**
     * Restaurant owner scans QR to verify and complete meal redemption.
     */
    @Transactional
    public QRVerificationResponseDTO verifyQRCode(QRVerificationRequestDTO request) {
        // 1. Parse QR data
        String[] parts = request.getQrCodeData().split("\\|");
        if (parts.length != 5) {
            throw new IllegalArgumentException("Invalid QR code format.");
        }

        Long orderId = Long.parseLong(parts[0]);
        Long restaurantId = Long.parseLong(parts[2]); 

        // 2. Validate restaurant owner and linkage to restaurant
        User owner = userRepository.findById(request.getOwnerId())
                .orElseThrow(() -> new ResourceNotFoundException("Owner not found with ID: " + request.getOwnerId()));

        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found with ID: " + restaurantId));

        // Authorization check: User must be the owner of the restaurant
        if (!restaurant.getOwner().getId().equals(owner.getId())) {
            throw new IllegalStateException("Authorization failed. You are not the owner/staff of this restaurant.");
        }

        // 3. Get order
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with ID: " + orderId));

        // 4. Validate order status and checks
        if (order.getSubscription() == null) {
            throw new IllegalStateException("Order is not linked to a subscription.");
        }
        
        if (order.getStatus() == OrderStatus.COMPLETED) {
            throw new IllegalStateException("This meal has already been redeemed.");
        }
        if (order.getStatus() == OrderStatus.FAILED) {
            throw new IllegalStateException("This order is invalid.");
        }
        
        // Check time validity (QR code expiration)
        if (!order.getOrderTime().toLocalDate().isEqual(LocalDate.now()) || 
            order.getOrderTime().plusMinutes(15).isBefore(LocalDateTime.now())) {
            
            // Mark as failed if expired/outdated before throwing
            order.setStatus(OrderStatus.FAILED);
            orderRepository.save(order);
            throw new IllegalStateException("QR code expired or is not valid for today. Please generate a new one.");
        }

        // 5. Mark order as completed
        order.setStatus(OrderStatus.COMPLETED);
        order.setOwnerVerified(true);
        // Set the updatedAt timestamp as the order is being finalized
        order.setUpdatedAt(LocalDateTime.now());
        orderRepository.save(order);

        // 6. Update subscription (Meal consumption is finalized here)
        Subscription subscription = order.getSubscription();
        
        subscription.setRemainingMeals(subscription.getRemainingMeals() - 1);
        
        // Update the daily tracking fields
        if (subscription.getLastMealDate() == null || !subscription.getLastMealDate().isEqual(LocalDate.now())) { 
             subscription.setMealsUsedToday(1); 
        } else {
             subscription.setMealsUsedToday(subscription.getMealsUsedToday() + 1); 
        }
        subscription.setLastMealDate(LocalDate.now());

        subscriptionRepository.save(subscription); 

        // 7. Return Response
        return new QRVerificationResponseDTO(
                true,
                "Meal verified successfully!",
                order.getId(),
                subscription.getId(),
                order.getUser().getName(), // customerName field
                order.getMealType().name(),
                subscription.getRemainingMeals(),
                LocalDateTime.now()
        );
    }

    private String generateQRData(Order order) {
        // Format: ORDER_ID|USER_ID|RESTAURANT_ID|DATE|MEAL_TYPE
        return String.format("%d|%d|%d|%s|%s",
                order.getId(),
                order.getUser().getId(),
                order.getRestaurant().getId(),
                LocalDate.now(),
                order.getMealType().name());
    }

    private String generateVerificationCode(Long orderId) {
        // Generate 6-digit code
        Random random = new Random();
        int code = 100000 + random.nextInt(900000); 
        return String.valueOf(code);
    }
}

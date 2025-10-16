package com.foodpe.backend.service;

import com.foodpe.backend.dto.QRCodeRequestDTO;
import com.foodpe.backend.dto.QRCodeResponseDTO;
import com.foodpe.backend.dto.QRVerificationRequestDTO;
import com.foodpe.backend.dto.QRVerificationResponseDTO;
import com.foodpe.backend.dto.StaticQRCodeResponseDTO; 
import com.foodpe.backend.exception.ResourceNotFoundException;
import com.foodpe.backend.model.*;
import com.foodpe.backend.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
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
     * NEW: Generates the content string for the restaurant's static QR code.
     * This content is scanned by the customer to start the transaction.
     * This is a read-only transaction as it only fetches restaurant data.
     */
    @Transactional(readOnly = true)
    public StaticQRCodeResponseDTO getStaticRestaurantQRCodeData(Long restaurantId) {
        // 1. Ensure the restaurant exists
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found with ID: " + restaurantId));

        // 2. Define the unique content for the QR code. 
        // We use a prefix for easy identification and validation on the client/app side.
        String qrContent = "FOODPE_R_" + restaurantId;

        return new StaticQRCodeResponseDTO(restaurant.getId(), qrContent);
    }

    /**
     * Generates a PENDING order after customer scans the static QR code.
     * The response contains the Order ID and Verification Code for staff confirmation.
     */
    @Transactional
    public QRCodeResponseDTO generateQRCode(QRCodeRequestDTO request) {
        // 1. Validate subscription and user ownership
        Subscription subscription = subscriptionRepository.findById(request.getSubscriptionId())
                .orElseThrow(() -> new ResourceNotFoundException("Subscription not found with ID: " + request.getSubscriptionId()));

        if (!subscription.getUser().getId().equals(request.getUserId())) {
            throw new IllegalStateException("Subscription does not belong to this user.");
        }

        // 2. Validate Restaurant (The ID scanned by the customer)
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
        
        // Generate and store a short, staff-verifiable code on the order
        String verificationCode = generateVerificationCode(); 
        order.setVerificationCode(verificationCode); 
        
        Order savedOrder = orderRepository.save(order);

        // We return the necessary information to show on the customer's phone for the staff.
        LocalDateTime expirationTime = LocalDateTime.now().plusMinutes(15);

        return new QRCodeResponseDTO(
                savedOrder.getId(),
                subscription.getId(),
                restaurant.getId(),
                restaurant.getName(),
                null, // No QR Data string returned here in this flow
                verificationCode, // Return the code the staff needs to check
                mealType.name(),
                expirationTime, 
                "Show this Order ID and Verification Code to restaurant staff"
        );
    }

    /**
     * Restaurant owner/staff uses the Order ID to verify and complete meal redemption.
     */
    @Transactional
    public QRVerificationResponseDTO verifyQRCode(QRVerificationRequestDTO request) {
        
        // 1. Get order using the Order ID provided by staff/customer
        Order order = orderRepository.findById(request.getOrderId())
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with ID: " + request.getOrderId()));

        // 2. Validate restaurant owner and linkage to restaurant
        User owner = userRepository.findById(request.getOwnerId())
                .orElseThrow(() -> new ResourceNotFoundException("Owner not found with ID: " + request.getOwnerId()));

        Restaurant restaurant = order.getRestaurant(); 

        // Authorization check: User must be the owner of the restaurant
        if (!restaurant.getOwner().getId().equals(owner.getId())) {
            throw new IllegalStateException("Authorization failed. You are not the owner/staff of this restaurant.");
        }

        // 3. Validate order status and checks
        if (order.getStatus() == OrderStatus.COMPLETED) {
            throw new IllegalStateException("This meal has already been redeemed.");
        }
        if (order.getStatus() == OrderStatus.FAILED) {
            throw new IllegalStateException("This order is invalid.");
        }
        
        // Check time validity (15 minute window)
        if (!order.getOrderTime().toLocalDate().isEqual(LocalDate.now()) || 
            order.getOrderTime().plusMinutes(15).isBefore(LocalDateTime.now())) {
            
            // Mark as failed if expired/outdated before throwing
            order.setStatus(OrderStatus.FAILED);
            orderRepository.save(order);
            throw new IllegalStateException("Redemption time expired. Please re-scan the QR code.");
        }

        // 4. Mark order as completed
        order.setStatus(OrderStatus.COMPLETED);
        order.setOwnerVerified(true);
        // REMOVED THE FAILING LINE: order.setUpdatedAt(LocalDateTime.now());
        // This is handled automatically by the @PreUpdate/UpdateTimestamp in the Order entity.
        orderRepository.save(order);

        // 5. Update subscription (Meal consumption is finalized here)
        Subscription subscription = order.getSubscription();
        
        if (subscription == null) {
            throw new IllegalStateException("Order is not linked to a subscription.");
        }
        
        subscription.setRemainingMeals(subscription.getRemainingMeals() - 1);
        
        // Update the daily tracking fields
        if (subscription.getLastMealDate() == null || !subscription.getLastMealDate().isEqual(LocalDate.now())) { 
            subscription.setMealsUsedToday(1); 
        } else {
            subscription.setMealsUsedToday(subscription.getMealsUsedToday() + 1); 
        }
        subscription.setLastMealDate(LocalDate.now());

        subscriptionRepository.save(subscription); 

        // 6. Return Response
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

    // Helper method
    private String generateVerificationCode() {
        // Generate a random 6-digit code for staff confirmation
        Random random = new Random();
        int code = 100000 + random.nextInt(900000); 
        return String.valueOf(code);
    }
}

package com.foodpe.backend.service;

import com.foodpe.backend.dto.OrderRequestDTO;
import com.foodpe.backend.dto.OrderResponseDTO;
import com.foodpe.backend.exception.ResourceNotFoundException;
import com.foodpe.backend.model.*;
import com.foodpe.backend.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service layer for handling core Order business logic, focusing on subscription validation 
 * (meal credit consumption) and transaction management for meal redemption.
 */
@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final RestaurantRepository restaurantRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final MenuRepository menuRepository;
    private final OrderItemRepository orderItemRepository;

    @Autowired
    public OrderService(OrderRepository orderRepository,
                        UserRepository userRepository,
                        RestaurantRepository restaurantRepository,
                        SubscriptionRepository subscriptionRepository,
                        MenuRepository menuRepository,
                        OrderItemRepository orderItemRepository) {
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
        this.restaurantRepository = restaurantRepository;
        this.subscriptionRepository = subscriptionRepository;
        this.menuRepository = menuRepository;
        this.orderItemRepository = orderItemRepository;
    }

    /**
     * Determines the current meal type based on the time of day.
     * NOTE: This is a placeholder and should use configurable time boundaries.
     */
    private MealType getCurrentMealType() {
        LocalTime now = LocalTime.now();
        if (now.isAfter(LocalTime.of(7, 0)) && now.isBefore(LocalTime.of(11, 0))) {
            return MealType.BREAKFAST;
        } else if (now.isAfter(LocalTime.of(11, 0)) && now.isBefore(LocalTime.of(16, 0))) {
            return MealType.LUNCH;
        } else if (now.isAfter(LocalTime.of(16, 0)) && now.isBefore(LocalTime.of(22, 0))) {
            return MealType.DINNER;
        }
        return MealType.LUNCH;
    }

    /**
     * Core business logic to place a new order. 
     * Ensures transaction safety for subscription meal consumption.
     * @param request The DTO containing the order details.
     * @return The response DTO of the newly created order.
     * @throws IllegalStateException If subscription is invalid, expired, or daily limit reached.
     */
    @Transactional
    public OrderResponseDTO placeOrder(OrderRequestDTO request) {
        if (request == null) {
            throw new IllegalArgumentException("Order request cannot be null");
        }

        // 1. Fetch Entities & Validate Existence
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + request.getUserId()));

        Restaurant restaurant = restaurantRepository.findById(request.getRestaurantId())
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found with ID: " + request.getRestaurantId()));

        // 2. Identify Subscription and perform locking/validation
        MealType currentMealType = getCurrentMealType();

        List<Subscription> activeSubs = subscriptionRepository.findActiveSubscriptions(user.getId(), LocalDate.now());
        Subscription subscription = activeSubs.isEmpty() ? null : activeSubs.get(0);
        boolean usesSubscription = false;

        if (subscription != null) {
            subscription = subscriptionRepository.findByIdForUpdate(subscription.getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Subscription not found for update."));

            if (subscription.getRemainingMeals() < 1) {
                throw new IllegalStateException("Subscription ID " + subscription.getId() + " has no remaining meals.");
            }

            // Validate that today’s meal type hasn’t already been redeemed
            List<Order> todayOrders = orderRepository.findBySubscriptionAndOrderTimeBetween(
                    subscription, LocalDateTime.now().with(LocalTime.MIN), LocalDateTime.now().with(LocalTime.MAX));

            if (todayOrders.stream().anyMatch(o -> o != null && o.getMealType() == currentMealType)) {
                throw new IllegalStateException("You have already redeemed your " + currentMealType + " meal today.");
            }

            usesSubscription = true;
        }

        // 3. Build Order and Calculate Price
Order newOrder = new Order(user, restaurant, subscription);
newOrder.setPaymentMethod(request.getPaymentMethod());
newOrder.setStatus(OrderStatus.PENDING);
newOrder.setMealType(currentMealType);
newOrder.setOrderTime(LocalDateTime.now());

// First map items (without touching totalAmount)
    List<OrderItem> items = request.getItems() != null ? request.getItems().stream().map(itemDto -> {
        if (itemDto == null) return null;
    
        Menu menu = menuRepository.findById(itemDto.getMenuId())
                .orElseThrow(() -> new ResourceNotFoundException("Menu item not found with ID: " + itemDto.getMenuId()));
    
        BigDecimal itemPrice = (menu.getPrice() != null ? menu.getPrice() : BigDecimal.ZERO)
                .multiply(BigDecimal.valueOf(itemDto.getQuantity() > 0 ? itemDto.getQuantity() : 0));
    
        OrderItem orderItem = new OrderItem();
        orderItem.setOrder(newOrder);
        orderItem.setMenu(menu);
        orderItem.setQuantity(itemDto.getQuantity());
        orderItem.setPrice(itemPrice.doubleValue());
    
        return orderItem;
        }).filter(i -> i != null).collect(Collectors.toList()) : Collections.emptyList();
         
         // Now compute total in a separate step
         BigDecimal finalTotalAmount = items.stream()
        .map(i -> BigDecimal.valueOf(i.getPrice()))
        .reduce(BigDecimal.ZERO, BigDecimal::add);


        // 4. Finalize Payment/Subscription Status
        if (usesSubscription) {
            newOrder.setTotalAmount(BigDecimal.ZERO);
            newOrder.setPaid(true);

            subscription.setRemainingMeals(subscription.getRemainingMeals() - 1);
            subscription.setLastMealDate(LocalDate.now());
            subscription.setMealsUsedToday(subscription.getMealsUsedToday() + 1);

            subscriptionRepository.save(subscription);
        } else {
            newOrder.setTotalAmount(finalTotalAmount);
            newOrder.setPaid(false);
        }

        // 5. Persistence
        Order savedOrder = orderRepository.save(newOrder);
        for (OrderItem item : items) {
            if (item != null) {
                item.setOrder(savedOrder);
            }
        }
        orderItemRepository.saveAll(items);

        // 6. Return DTO
        return new OrderResponseDTO(savedOrder);
    }

    /**
     * Retrieves a list of orders for a specific user and maps them to DTOs.
     */
    @Transactional(readOnly = true)
    public List<OrderResponseDTO> getOrdersByUserId(Long userId) {
        userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + userId));

        return orderRepository.findByUserId(userId).stream()
                .map(OrderResponseDTO::new)
                .collect(Collectors.toList());
    }

    /**
     * Retrieves a single order by ID, ensuring it belongs to the specified user.
     */
    @Transactional(readOnly = true)
    public OrderResponseDTO getOrderById(Long orderId, Long userId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with ID: " + orderId));

        if (order.getUser() == null || !order.getUser().getId().equals(userId)) {
            throw new IllegalStateException("Access denied. Order does not belong to user.");
        }

        return new OrderResponseDTO(order);
    }
}

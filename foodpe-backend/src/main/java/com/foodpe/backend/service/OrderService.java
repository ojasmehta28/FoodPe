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
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.NoSuchElementException; // Added for catching element not found errors

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final RestaurantRepository restaurantRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final MenuRepository menuRepository;
    private final OrderItemRepository orderItemRepository;
    private final CapacityService capacityService; // <-- NEW Dependency

    @Autowired
    public OrderService(OrderRepository orderRepository,
                        UserRepository userRepository,
                        RestaurantRepository restaurantRepository,
                        SubscriptionRepository subscriptionRepository,
                        MenuRepository menuRepository,
                        OrderItemRepository orderItemRepository,
                        CapacityService capacityService) { // <-- Injected
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
        this.restaurantRepository = restaurantRepository;
        this.subscriptionRepository = subscriptionRepository;
        this.menuRepository = menuRepository;
        this.orderItemRepository = orderItemRepository;
        this.capacityService = capacityService; // <-- Assigned
    }

    /**
     * Determine the current meal type based on the time of day.
     * @return The determined MealType (BREAKFAST, LUNCH, or DINNER).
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
        return MealType.LUNCH; // fallback
    }

    /**
     * Core business logic to place an order.
     * This method now includes a capacity check for subscription orders.
     * @param request The DTO containing the order details.
     * @return OrderResponseDTO representing the newly placed order.
     */
    @Transactional
    public OrderResponseDTO placeOrder(OrderRequestDTO request) {

        if (request == null) {
            throw new NullPointerException("Order request cannot be null");
        }

        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + request.getUserId()));

        Restaurant restaurant = restaurantRepository.findById(request.getRestaurantId())
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found with ID: " + request.getRestaurantId()));

        MealType currentMealType = getCurrentMealType();
        boolean usesSubscription = false;
        Subscription subscription = null;

        // Check for active subscription
        List<Subscription> activeSubs = subscriptionRepository.findActiveSubscriptions(user.getId(), LocalDate.now());
        if (!activeSubs.isEmpty()) {
            subscription = subscriptionRepository.findByIdForUpdate(activeSubs.get(0).getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Subscription not found for update"));

            if (subscription.getRemainingMeals() == null || subscription.getRemainingMeals() < 1) {
                throw new IllegalStateException("No remaining meals in your subscription.");
            }

            List<Order> todayOrders = orderRepository.findBySubscriptionAndOrderTimeBetween(
                    subscription, LocalDateTime.now().with(LocalTime.MIN), LocalDateTime.now().with(LocalTime.MAX));

            boolean alreadyUsedToday = todayOrders.stream()
                    .anyMatch(o -> o.getMealType() == currentMealType);
            if (alreadyUsedToday) {
                throw new IllegalStateException("You have already redeemed your " + currentMealType + " meal today.");
            }
            
            // --- CAPACITY CHECK AND RESERVATION (NEW LOGIC) ---
            try {
                // Assuming one meal redemption reserves one slot
                capacityService.reserveSlots(restaurant.getId(), LocalDate.now(), 1); 
            } catch (NoSuchElementException e) {
                throw new ResourceNotFoundException("Restaurant capacity details not found for today.");
            } catch (IllegalStateException e) {
                throw new IllegalStateException("Meal redemption failed: Restaurant is currently at full capacity for today.");
            }
            // --- END NEW LOGIC ---

            usesSubscription = true;
        }

        // Calculate total
        BigDecimal finalTotalAmount = BigDecimal.ZERO;
        List<OrderItem> items = new ArrayList<>();

        if (request.getItems() != null) {
            for (var itemDto : request.getItems()) {
                if (itemDto == null) continue;

                Menu menu = menuRepository.findById(itemDto.getMenuId())
                        .orElseThrow(() -> new ResourceNotFoundException("Menu item not found with ID: " + itemDto.getMenuId()));

                BigDecimal menuPrice = Optional.ofNullable(menu.getPrice()).orElse(BigDecimal.ZERO);
                int quantity = itemDto.getQuantity() > 0 ? itemDto.getQuantity() : 0;
                BigDecimal itemPrice = menuPrice.multiply(BigDecimal.valueOf(quantity));

                finalTotalAmount = finalTotalAmount.add(itemPrice);

                OrderItem orderItem = new OrderItem();
                orderItem.setMenu(menu);
                orderItem.setQuantity(quantity);
                orderItem.setPrice(itemPrice.doubleValue());
                items.add(orderItem);
            }
        }

        // FIX: Replaced the failing parameterized constructor with the no-args constructor
        // and explicit setters, which is a safer pattern for JPA entities.
        Order order = new Order();
        order.setUser(user);
        order.setRestaurant(restaurant);
        order.setSubscription(subscription);

        // Set the initial status for a new order
        order.setStatus(OrderStatus.PENDING);
        order.setOrderTime(LocalDateTime.now());
        order.setPaymentMethod(request.getPaymentMethod());
        order.setPaid(usesSubscription);
        order.setMealType(currentMealType);

        if (usesSubscription) {
            order.setTotalAmount(BigDecimal.ZERO);
            
            // Subscription update logic (Only executes after successful capacity reservation)
            subscription.setRemainingMeals(subscription.getRemainingMeals() - 1);
            if (subscription.getLastMealDate() == null || !subscription.getLastMealDate().isEqual(LocalDate.now())) {
                subscription.setMealsUsedToday(1);
            } else {
                subscription.setMealsUsedToday(subscription.getMealsUsedToday() + 1);
            }
            subscription.setLastMealDate(LocalDate.now());
            subscriptionRepository.save(subscription);
            
        } else {
            order.setTotalAmount(finalTotalAmount);
            // Non-subscription orders do NOT affect capacity in this implementation.
            // If non-subscription orders should reserve a slot, the capacity check logic
            // should be moved outside the 'if (usesSubscription)' block.
        }

        Order savedOrder = orderRepository.save(order);
        for (OrderItem item : items) {
            item.setOrder(savedOrder);
        }
        orderItemRepository.saveAll(items);

        return new OrderResponseDTO(savedOrder);
    }

    /**
     * Retrieve all orders for a user.
     * @param userId The ID of the user whose orders are to be fetched.
     * @return A list of OrderResponseDTOs.
     * @throws ResourceNotFoundException if the user is not found.
     */
    @Transactional(readOnly = true)
    public List<OrderResponseDTO> getOrdersByUserId(Long userId) {
        userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + userId));

        List<Order> orders = orderRepository.findByUserId(userId);
        return orders.stream()
                     .map(OrderResponseDTO::new)
                     .collect(Collectors.toList());
    }

    /**
     * Retrieve order by ID and ensure it belongs to the authenticated user.
     * @param orderId The ID of the order to retrieve.
     * @param userId The ID of the user requesting the order.
     * @return OrderResponseDTO for the requested order.
     * @throws ResourceNotFoundException if the order is not found.
     * @throws IllegalStateException if the order does not belong to the user.
     */
    @Transactional(readOnly = true)
    public OrderResponseDTO getOrderById(Long orderId, Long userId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with ID: " + orderId));

        if (!order.getUser().getId().equals(userId)) {
            throw new IllegalStateException("Access denied: order does not belong to user.");
        }
        return new OrderResponseDTO(order);
    }
}

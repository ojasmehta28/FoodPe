package com.foodpe.backend.controller;

import com.foodpe.backend.dto.MealScanRequest;
import com.foodpe.backend.dto.SubscriptionRequest;
import com.foodpe.backend.dto.SubscriptionResponseDTO;
import com.foodpe.backend.model.*;
import com.foodpe.backend.repository.*;
import com.foodpe.backend.service.SubscriptionService;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/subscriptions")
public class SubscriptionController {

    private final SubscriptionService subscriptionService;
    private final SubscriptionRepository subscriptionRepository;
    private final UserRepository userRepository;
    private final RestaurantRepository restaurantRepository;
    private final WalletRepository walletRepository;
    private final WalletTransactionRepository walletTransactionRepository;
    private final OrderRepository orderRepository;
    private final PlanRepository planRepository;

    public SubscriptionController(SubscriptionService subscriptionService,
                                  SubscriptionRepository subscriptionRepository,
                                  UserRepository userRepository,
                                  RestaurantRepository restaurantRepository,
                                  WalletRepository walletRepository,
                                  WalletTransactionRepository walletTransactionRepository,
                                  OrderRepository orderRepository,
                                  PlanRepository planRepository) {
        this.subscriptionService = subscriptionService;
        this.subscriptionRepository = subscriptionRepository;
        this.userRepository = userRepository;
        this.restaurantRepository = restaurantRepository;
        this.walletRepository = walletRepository;
        this.walletTransactionRepository = walletTransactionRepository;
        this.orderRepository = orderRepository;
        this.planRepository = planRepository;
    }

    // -------------------------
    // Create new subscription
    // -------------------------
    @PostMapping
    public SubscriptionResponseDTO createSubscription(@RequestBody SubscriptionRequest request) {
        return subscriptionService.createSubscription(request);
    }

    // -------------------------
    // Get subscription by id
    // -------------------------
    @GetMapping("/{id}")
    public Subscription getSubscription(@PathVariable Long id) {
        return subscriptionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Subscription not found with id: " + id));
    }

    // -------------------------
    // Get all subscribed users
    // -------------------------
    @GetMapping("/subscribed-users")
    public List<User> getSubscribedUsers() {
        return subscriptionRepository.findAll().stream()
                .map(Subscription::getUser)
                .distinct()
                .collect(Collectors.toList());
    }

    // -------------------------
    // Get active subscribed users
    // -------------------------
    @GetMapping("/active-subscribed-users")
    public List<User> getActiveSubscribedUsers() {
        LocalDate today = LocalDate.now();
        return subscriptionRepository.findAll().stream()
                .filter(s -> !s.getStartDate().isAfter(today) &&
                        !s.getEndDate().isBefore(today) &&
                        s.getStatus() == SubscriptionStatus.ACTIVE)
                .map(Subscription::getUser)
                .distinct()
                .collect(Collectors.toList());
    }

    // -------------------------
    // Get active subscriptions
    // -------------------------
    @GetMapping("/active-subscriptions")
    public List<Subscription> getActiveSubscriptions() {
        LocalDate today = LocalDate.now();
        return subscriptionRepository.findAll().stream()
                .filter(s -> !s.getStartDate().isAfter(today) &&
                        !s.getEndDate().isBefore(today) &&
                        s.getStatus() == SubscriptionStatus.ACTIVE)
                .collect(Collectors.toList());
    }

    // -------------------------
    // Pause subscription
    // -------------------------
    @PutMapping("/{id}/pause")
    public Subscription pauseSubscription(@PathVariable Long id) {
        Subscription subscription = subscriptionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Subscription not found with id: " + id));
        subscription.setStatus(SubscriptionStatus.PAUSED);
        return subscriptionRepository.save(subscription);
    }

    // -------------------------
    // Resume subscription
    // -------------------------
    @PutMapping("/{id}/resume")
    public Subscription resumeSubscription(@PathVariable Long id) {
        Subscription subscription = subscriptionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Subscription not found with id: " + id));
        subscription.setStatus(SubscriptionStatus.ACTIVE);
        return subscriptionRepository.save(subscription);
    }

    // -------------------------
    // Cancel subscription (refund 50%)
    // -------------------------
    @PutMapping("/{id}/cancel")
    public Subscription cancelSubscription(@PathVariable Long id) {
        Subscription subscription = subscriptionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Subscription not found with id: " + id));
        subscription.setStatus(SubscriptionStatus.CANCELED);

        if (subscription.getPrice() == null || subscription.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("Subscription price invalid, cannot process refund.");
        }

        Wallet wallet = walletRepository.findByUserId(subscription.getUser().getId())
                .orElseThrow(() -> new RuntimeException("Wallet not found for user"));

        // ✅ Refund = 50% of subscription price
        BigDecimal refundAmount = subscription.getPrice().divide(BigDecimal.valueOf(2));

        // ✅ Add refund back to wallet
        wallet.setBalance(wallet.getBalance().add(refundAmount));
        walletRepository.save(wallet);

        // ✅ Record refund transaction
        WalletTransaction refund = new WalletTransaction();
        refund.setWallet(wallet);
        refund.setAmount(refundAmount);
        refund.setType(TransactionType.REFUND);
        refund.setDescription("Refund for cancelled FoodPe subscription");
        refund.setTimestamp(LocalDateTime.now());
        walletTransactionRepository.save(refund);

        return subscriptionRepository.save(subscription);
    }

    // -------------------------
    // QR Scan (FitPass style - visit any restaurant)
    // -------------------------
   @PostMapping("/scan")
    @Transactional
    public ResponseEntity<?> scanMeal(@RequestBody MealScanRequest request) {
        // Basic validation
        if (request == null || request.getSubscriptionId() == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "subscriptionId is required"));
        }
        if (request.getRestaurantId() == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "restaurantId is required"));
        }
        

        Subscription subscription = subscriptionRepository.findById(request.getSubscriptionId())
                .orElseThrow(() -> new RuntimeException("Subscription not found"));

        // Optional ownership check
        if (request.getUserId() != null && !subscription.getUser().getId().equals(request.getUserId())) {
            return ResponseEntity.badRequest().body(Map.of("error", "Subscription does not belong to this user"));
        }

        Restaurant restaurant = restaurantRepository.findById(request.getRestaurantId())
                .orElseThrow(() -> new RuntimeException("Restaurant not found"));

        // If you have a flagged field for verification, check it (if not present just remove this)
        // Example field name: isVerified() OR getIsVerified() depending on your Restaurant entity
        try {
            // Defensive: if method exists, call it
            boolean verified = false;
            try {
                // if you used "isVerified" boolean
                verified = (boolean) Restaurant.class.getMethod("isVerified").invoke(restaurant);
            } catch (NoSuchMethodException ms) {
                try {
                    // if you used getIsVerified()
                    verified = (boolean) Restaurant.class.getMethod("getIsVerified").invoke(restaurant);
                } catch (NoSuchMethodException | IllegalAccessException ignore) {
                    // no verification field — treat as verified by default for now
                    verified = true;
                }
            }
            if (!verified) {
                return ResponseEntity.badRequest().body(Map.of("error", "This restaurant is not verified. Meal scan not allowed."));
            }
        } catch (Exception ex) {
            // reflection issues -> fallback allow (do not block dev)
        }
        

        LocalDate today = LocalDate.now();

        // active & date checks
        if (subscription.getStatus() != SubscriptionStatus.ACTIVE ||
                (subscription.getStartDate() != null && subscription.getStartDate().isAfter(today)) ||
                (subscription.getEndDate() != null && subscription.getEndDate().isBefore(today))) {
            return ResponseEntity.badRequest().body(Map.of("error", "Subscription is not active or expired"));
        }

        // normalize nulls
        int mealsUsedToday = (subscription.getMealsUsedToday() == null) ? 0 : subscription.getMealsUsedToday();
        int remainingMeals = (subscription.getRemainingMeals() == null) ? 0 : subscription.getRemainingMeals();

        // daily reset (if lastMealDate is before today)
        if (subscription.getLastMealDate() == null || subscription.getLastMealDate().isBefore(today)) {
            mealsUsedToday = 0;
            subscription.setMealsUsedToday(0);
            subscription.setLastMealDate(today);
        }

        // daily limit check (hard-coded 1 meal per day)
        if (mealsUsedToday >= 1) {
            return ResponseEntity.badRequest().body(Map.of("error", "Daily meal limit reached (1 per day). Try again tomorrow."));
        }

        // remaining meals check
        if (remainingMeals <= 0) {
            return ResponseEntity.badRequest().body(Map.of("error", "No meals remaining in subscription"));
        }

        // decrement counters
        remainingMeals = remainingMeals - 1;
        mealsUsedToday = mealsUsedToday + 1;

        subscription.setRemainingMeals(remainingMeals);
        subscription.setMealsUsedToday(mealsUsedToday);
        subscription.setLastMealDate(today);
        subscriptionRepository.save(subscription);

        // create order record: ownerVerified=false so restaurant owner can verify later
        Order order = new Order();
        order.setSubscription(subscription);
        order.setRestaurant(restaurant);
        order.setOrderTime(LocalDateTime.now());
        order.setStatus(OrderStatus.COMPLETED);
        order.setOwnerVerified(false);
        orderRepository.save(order);

        // Response payload
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("orderId", order.getId());
        response.put("restaurantId", restaurant.getId());
        response.put("restaurantName", restaurant.getName());
        response.put("remainingMeals", subscription.getRemainingMeals());
        response.put("mealsUsedToday", subscription.getMealsUsedToday());
        response.put("message", "Meal successfully redeemed at " + restaurant.getName());

        return ResponseEntity.ok(response);
    }

    // -------------------------
    // Get all subscriptions for a user
    // -------------------------
    @GetMapping("/user/{userId}")
    public List<Subscription> getUserSubscriptions(@PathVariable Long userId) {
        return subscriptionRepository.findAll().stream()
                .filter(s -> s.getUser().getId().equals(userId))
                .collect(Collectors.toList());
    }

    // -------------------------
    // Get order history for a user (shows all restaurants visited)
    // -------------------------
    @GetMapping("/{userId}/orders")
    public List<Order> getUserOrders(@PathVariable Long userId) {
        return orderRepository.findAll().stream()
                .filter(o -> o.getSubscription() != null && o.getSubscription().getUser() != null &&
                        o.getSubscription().getUser().getId().equals(userId))
                .collect(Collectors.toList());
    }
}

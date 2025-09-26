package com.foodpe.backend.controller;

import com.foodpe.backend.dto.MealScanRequest;
import com.foodpe.backend.dto.SubscriptionRequest;
import com.foodpe.backend.model.*;
import com.foodpe.backend.repository.*;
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

    private final SubscriptionRepository subscriptionRepository;
    private final UserRepository userRepository;
    private final RestaurantRepository restaurantRepository;
    private final WalletRepository walletRepository;
    private final WalletTransactionRepository walletTransactionRepository;
    private final OrderRepository orderRepository;
    private final PlanRepository planRepository;

    public SubscriptionController(SubscriptionRepository subscriptionRepository,
                                  UserRepository userRepository,
                                  RestaurantRepository restaurantRepository,
                                  WalletRepository walletRepository,
                                  WalletTransactionRepository walletTransactionRepository,
                                  OrderRepository orderRepository,
                                  PlanRepository planRepository) {
        this.subscriptionRepository = subscriptionRepository;
        this.userRepository = userRepository;
        this.restaurantRepository = restaurantRepository;
        this.walletRepository = walletRepository;
        this.walletTransactionRepository = walletTransactionRepository;
        this.orderRepository = orderRepository;
        this.planRepository = planRepository;
    }

    // -------------------------
    // Create new subscription (linked to Plan)
    // -------------------------
    @PostMapping
    public Subscription createSubscription(@RequestBody SubscriptionRequest request) {
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found"));

        Plan plan = planRepository.findById(request.getPlanId())
                .orElseThrow(() -> new RuntimeException("Plan not found"));

        Wallet wallet = walletRepository.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("Wallet not found for user"));

        // ✅ Check wallet balance
        if (wallet.getBalance().compareTo(plan.getPrice()) < 0) {
            throw new RuntimeException("Insufficient balance in wallet. Please recharge!");
        }

        // ✅ Deduct plan price
        wallet.setBalance(wallet.getBalance().subtract(plan.getPrice()));
        walletRepository.save(wallet);

        WalletTransaction transaction = new WalletTransaction();
        transaction.setWallet(wallet);
        transaction.setAmount(plan.getPrice());
        transaction.setType(TransactionType.DEBIT);
        transaction.setDescription("Subscription payment for plan: " + plan.getName());
        transaction.setTimestamp(LocalDateTime.now());
        walletTransactionRepository.save(transaction);

        // ✅ Create subscription
        Subscription subscription = new Subscription();
        subscription.setUser(user);
        subscription.setPlan(plan);
        // REMOVED: subscription.setPlanType(plan.getName()); // This method doesn't exist
        subscription.setStartDate(LocalDate.now());
        subscription.setEndDate(LocalDate.now().plusDays(plan.getDurationInDays()));
        subscription.setStatus(SubscriptionStatus.ACTIVE);
        subscription.setPrice(plan.getPrice());
        
        // Use plan's mealCount if available, otherwise use request value or default to 20
        Integer remainingMeals = plan.getMealCount() != null ? plan.getMealCount() : 
                                (request.getMealsIncluded() != null ? request.getMealsIncluded() : 20);
        subscription.setRemainingMeals(remainingMeals);
        subscription.setMealsUsedToday(0);
        subscription.setLastMealDate(null);

        return subscriptionRepository.save(subscription);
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
        subscription.setStatus(SubscriptionStatus.CANCELLED);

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
        if (request.getSubscriptionId() == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "subscriptionId is required"));
        }
        if (request.getRestaurantId() == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "restaurantId is required"));
        }

        Subscription subscription = subscriptionRepository.findById(request.getSubscriptionId())
                .orElseThrow(() -> new RuntimeException("Subscription not found"));

        if (request.getUserId() != null && !subscription.getUser().getId().equals(request.getUserId())) {
            return ResponseEntity.badRequest().body(Map.of("error", "Subscription does not belong to this user"));
        }

        Restaurant restaurant = restaurantRepository.findById(request.getRestaurantId())
                .orElseThrow(() -> new RuntimeException("Restaurant not found"));

        if (!restaurant.isVerified()) {
            return ResponseEntity.badRequest().body(Map.of("error", "This restaurant is not verified. Meal scan not allowed."));
        }

        LocalDate today = LocalDate.now();

        if (subscription.getStatus() != SubscriptionStatus.ACTIVE ||
                (subscription.getStartDate() != null && subscription.getStartDate().isAfter(today)) ||
                (subscription.getEndDate() != null && subscription.getEndDate().isBefore(today))) {
            return ResponseEntity.badRequest().body(Map.of("error", "Subscription is not active or expired"));
        }

        int mealsUsedToday = (subscription.getMealsUsedToday() == null) ? 0 : subscription.getMealsUsedToday();
        int remainingMeals = (subscription.getRemainingMeals() == null) ? 0 : subscription.getRemainingMeals();

        if (subscription.getLastMealDate() == null || subscription.getLastMealDate().isBefore(today)) {
            mealsUsedToday = 0;
            subscription.setMealsUsedToday(0);
            subscription.setLastMealDate(today);
        }

        if (mealsUsedToday >= 1) {
            return ResponseEntity.badRequest().body(Map.of("error", "Daily meal limit reached (1 per day). Try again tomorrow."));
        }

        if (remainingMeals <= 0) {
            return ResponseEntity.badRequest().body(Map.of("error", "No meals remaining in subscription"));
        }

        remainingMeals = remainingMeals - 1;
        mealsUsedToday = mealsUsedToday + 1;

        subscription.setRemainingMeals(remainingMeals);
        subscription.setMealsUsedToday(mealsUsedToday);
        subscription.setLastMealDate(today);
        subscriptionRepository.save(subscription);

        Order order = new Order();
        order.setSubscription(subscription);
        order.setRestaurant(restaurant);
        order.setOrderTime(LocalDateTime.now());
        order.setStatus(OrderStatus.SUCCESS);
        orderRepository.save(order);

        return ResponseEntity.ok(Map.of(
                "orderId", order.getId(),
                "restaurant", restaurant.getName(),
                "remainingMeals", subscription.getRemainingMeals(),
                "mealsUsedToday", subscription.getMealsUsedToday(),
                "restaurantId", restaurant.getId(),
                "restaurantName", restaurant.getName(),
                "message", "Meal successfully redeemed at " + restaurant.getName()
        ));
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
    // Get order history for a user
    // -------------------------
    @GetMapping("/{userId}/orders")
    public List<Order> getUserOrders(@PathVariable Long userId) {
        return orderRepository.findAll().stream()
                .filter(o -> o.getSubscription() != null && o.getSubscription().getUser() != null &&
                        o.getSubscription().getUser().getId().equals(userId))
                .collect(Collectors.toList());
    }
}
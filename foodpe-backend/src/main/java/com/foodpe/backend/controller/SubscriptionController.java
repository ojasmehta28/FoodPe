package com.foodpe.backend.controller;

import com.foodpe.backend.dto.MealScanRequest;
import com.foodpe.backend.dto.SubscriptionRequest;
import com.foodpe.backend.model.*;
import com.foodpe.backend.repository.*;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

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

    public SubscriptionController(SubscriptionRepository subscriptionRepository,
                                  UserRepository userRepository,
                                  RestaurantRepository restaurantRepository,
                                  WalletRepository walletRepository,
                                  WalletTransactionRepository walletTransactionRepository,
                                  OrderRepository orderRepository) {
        this.subscriptionRepository = subscriptionRepository;
        this.userRepository = userRepository;
        this.restaurantRepository = restaurantRepository;
        this.walletRepository = walletRepository;
        this.walletTransactionRepository = walletTransactionRepository;
        this.orderRepository = orderRepository;
    }

    // -------------------------
    // Create new subscription (FitPass style - global access)
    // -------------------------
    @PostMapping
    public Subscription createSubscription(@RequestBody SubscriptionRequest request) {
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found"));

        Wallet wallet = walletRepository.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("Wallet not found for user"));

        // Check wallet balance
        if (request.getPrice() != null && wallet.getBalance() < request.getPrice()) {
            throw new RuntimeException("Insufficient balance in wallet. Please recharge!");
        }

        // Deduct from wallet if price > 0
        if (request.getPrice() != null && request.getPrice() > 0) {
            wallet.setBalance(wallet.getBalance() - request.getPrice());
            walletRepository.save(wallet);

            WalletTransaction transaction = new WalletTransaction();
            transaction.setWallet(wallet);
            transaction.setAmount(request.getPrice());
            transaction.setType(TransactionType.DEBIT);
            transaction.setDescription("Global subscription payment for FoodPe plan: " + request.getPlanType());
            transaction.setTimestamp(LocalDateTime.now());
            walletTransactionRepository.save(transaction);
        }

        // Create global subscription (no restaurant binding - FitPass style)
        Subscription subscription = new Subscription();
        subscription.setUser(user);
        subscription.setPlanType(request.getPlanType());
        subscription.setStartDate(request.getStartDate());
        subscription.setEndDate(request.getEndDate());
        subscription.setStatus(SubscriptionStatus.ACTIVE);
        subscription.setPrice(request.getPrice());

        Integer included = (request.getMealsIncluded() != null) ? request.getMealsIncluded() : 0;
        subscription.setRemainingMeals(included);
        subscription.setMealsUsedToday(0);
        subscription.setLastMealDate(null);

        return subscriptionRepository.save(subscription);
    }

    // -------------------------
    // Get subscription by id
    // -------------------------
    @GetMapping("/{id}")
    public Subscription getSubscription(@PathVariable Long id) {
        return subscriptionRepository.findById(id).orElseThrow();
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
        Subscription subscription = subscriptionRepository.findById(id).orElseThrow();
        subscription.setStatus(SubscriptionStatus.PAUSED);
        return subscriptionRepository.save(subscription);
    }

    // -------------------------
    // Resume subscription
    // -------------------------
    @PutMapping("/{id}/resume")
    public Subscription resumeSubscription(@PathVariable Long id) {
        Subscription subscription = subscriptionRepository.findById(id).orElseThrow();
        subscription.setStatus(SubscriptionStatus.ACTIVE);
        return subscriptionRepository.save(subscription);
    }

    // -------------------------
    // Cancel subscription (refund 50%)
    // -------------------------
    @PutMapping("/{id}/cancel")
    public Subscription cancelSubscription(@PathVariable Long id) {
        Subscription subscription = subscriptionRepository.findById(id).orElseThrow();
        subscription.setStatus(SubscriptionStatus.CANCELLED);

        if (subscription.getPrice() == null || subscription.getPrice() <= 0) {
            throw new RuntimeException("Subscription price invalid, cannot process refund.");
        }

        Wallet wallet = walletRepository.findByUserId(subscription.getUser().getId())
                .orElseThrow(() -> new RuntimeException("Wallet not found for user"));

        double refundAmount = subscription.getPrice() / 2;
        wallet.setBalance(wallet.getBalance() + refundAmount);
        walletRepository.save(wallet);

        WalletTransaction refund = new WalletTransaction();
        refund.setWallet(wallet);
        refund.setAmount(refundAmount);
        refund.setType(TransactionType.REFUND);
        refund.setDescription("Refund for cancelled global FoodPe subscription");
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
        // basic validations
        if (request.getSubscriptionId() == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "subscriptionId is required"));
        }
        if (request.getRestaurantId() == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "restaurantId is required"));
        }

        Subscription subscription = subscriptionRepository.findById(request.getSubscriptionId())
                .orElseThrow(() -> new RuntimeException("Subscription not found"));

        // optional ownership check
        if (request.getUserId() != null && !subscription.getUser().getId().equals(request.getUserId())) {
            return ResponseEntity.badRequest().body(Map.of("error", "Subscription does not belong to this user"));
        }

        // validate restaurant exists (FitPass style - can visit any partner restaurant)
        Restaurant restaurant = restaurantRepository.findById(request.getRestaurantId())
                .orElseThrow(() -> new RuntimeException("Restaurant not found"));

        LocalDate today = LocalDate.now();

        // active & date checks
        if (subscription.getStatus() != SubscriptionStatus.ACTIVE ||
                subscription.getStartDate() != null && subscription.getStartDate().isAfter(today) ||
                subscription.getEndDate() != null && subscription.getEndDate().isBefore(today)) {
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

        // daily limit check (hard-coded 1 - FitPass style daily limit)
        if (mealsUsedToday >= 1) {
            return ResponseEntity.badRequest().body(Map.of("error", "Daily meal limit reached (1 per day). Try again tomorrow."));
        }

        // remaining meals check
        if (remainingMeals <= 0) {
            return ResponseEntity.badRequest().body(Map.of("error", "No meals remaining in subscription"));
        }

        // update counters
        remainingMeals = remainingMeals - 1;
        mealsUsedToday = mealsUsedToday + 1;

        subscription.setRemainingMeals(remainingMeals);
        subscription.setMealsUsedToday(mealsUsedToday);
        subscription.setLastMealDate(today);
        subscriptionRepository.save(subscription);

        // record order (link subscription + restaurant for tracking)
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
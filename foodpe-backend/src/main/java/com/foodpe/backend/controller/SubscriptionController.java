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

    // ✅ Create subscription with optional wallet deduction
    @PostMapping
    public Subscription createSubscription(@RequestBody SubscriptionRequest request) {
        User user = userRepository.findById(request.getUserId()).orElseThrow();
        Restaurant restaurant = restaurantRepository.findById(request.getRestaurantId()).orElseThrow();

        Wallet wallet = walletRepository.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("Wallet not found for user"));

        if (request.getPrice() != null && wallet.getBalance() < request.getPrice()) {
            throw new RuntimeException("Insufficient balance in wallet. Please recharge!");
        }

        if (request.getPrice() != null) {
            wallet.setBalance(wallet.getBalance() - request.getPrice());
            walletRepository.save(wallet);

            WalletTransaction transaction = new WalletTransaction();
            transaction.setWallet(wallet);
            transaction.setAmount(request.getPrice());
            transaction.setType(TransactionType.DEBIT);
            transaction.setDescription("Subscription payment for " + restaurant.getName());
            walletTransactionRepository.save(transaction);
        }

        Subscription subscription = new Subscription();
        subscription.setUser(user);
        subscription.setRestaurant(restaurant);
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

    @GetMapping("/{id}")
    public Subscription getSubscription(@PathVariable Long id) {
        return subscriptionRepository.findById(id).orElseThrow();
    }

    @GetMapping("/subscribed-users")
    public List<User> getSubscribedUsers() {
        return subscriptionRepository.findAll().stream()
                .map(Subscription::getUser)
                .distinct()
                .collect(Collectors.toList());
    }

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

    @GetMapping("/active-subscriptions")
    public List<Subscription> getActiveSubscriptions() {
        LocalDate today = LocalDate.now();
        return subscriptionRepository.findAll().stream()
                .filter(s -> !s.getStartDate().isAfter(today) &&
                        !s.getEndDate().isBefore(today) &&
                        s.getStatus() == SubscriptionStatus.ACTIVE)
                .collect(Collectors.toList());
    }

    @PutMapping("/{id}/pause")
    public Subscription pauseSubscription(@PathVariable Long id) {
        Subscription subscription = subscriptionRepository.findById(id).orElseThrow();
        subscription.setStatus(SubscriptionStatus.PAUSED);
        return subscriptionRepository.save(subscription);
    }

    @PutMapping("/{id}/resume")
    public Subscription resumeSubscription(@PathVariable Long id) {
        Subscription subscription = subscriptionRepository.findById(id).orElseThrow();
        subscription.setStatus(SubscriptionStatus.ACTIVE);
        return subscriptionRepository.save(subscription);
    }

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
        refund.setDescription("Refund for cancelled subscription of " + subscription.getRestaurant().getName());
        walletTransactionRepository.save(refund);

        return subscriptionRepository.save(subscription);
    }

    // ✅ Single QR-scan endpoint (Daily limit = 1)
    @PostMapping("/scan")
    @Transactional
    public ResponseEntity<?> scanMeal(@RequestBody MealScanRequest request) {
        Subscription subscription = subscriptionRepository.findById(request.getSubscriptionId())
                .orElseThrow(() -> new RuntimeException("Subscription not found"));

        if (request.getUserId() != null && !subscription.getUser().getId().equals(request.getUserId())) {
            return ResponseEntity.badRequest().body(Map.of("error", "Subscription does not belong to this user"));
        }

        LocalDate today = LocalDate.now();

        if (subscription.getStatus() != SubscriptionStatus.ACTIVE ||
                subscription.getStartDate().isAfter(today) ||
                subscription.getEndDate().isBefore(today)) {
            return ResponseEntity.badRequest().body(Map.of("error", "Subscription is not active or expired"));
        }

        if (subscription.getLastMealDate() == null || subscription.getLastMealDate().isBefore(today)) {
            subscription.setMealsUsedToday(0);
            subscription.setLastMealDate(today);
        }

        if (subscription.getMealsUsedToday() >= 1) {
            return ResponseEntity.badRequest().body(Map.of("error", "Daily meal limit reached (1 per day). Try again tomorrow."));
        }

        if (subscription.getRemainingMeals() == null || subscription.getRemainingMeals() <= 0) {
            return ResponseEntity.badRequest().body(Map.of("error", "No meals remaining in subscription"));
        }

        subscription.setRemainingMeals(subscription.getRemainingMeals() - 1);
        subscription.setMealsUsedToday(subscription.getMealsUsedToday() + 1);
        subscription.setLastMealDate(today);
        subscriptionRepository.save(subscription);

        Order order = new Order();
        order.setSubscription(subscription);
        order.setOrderTime(LocalDateTime.now());
        order.setStatus(OrderStatus.SUCCESS);
        orderRepository.save(order);

        return ResponseEntity.ok(Map.of(
                "orderId", order.getId(),
                "remainingMeals", subscription.getRemainingMeals(),
                "mealsUsedToday", subscription.getMealsUsedToday()
        ));
    }

    // 🆕 Get all subscriptions for a user
    @GetMapping("/user/{userId}")
    public List<Subscription> getUserSubscriptions(@PathVariable Long userId) {
        return subscriptionRepository.findAll().stream()
                .filter(s -> s.getUser().getId().equals(userId))
                .collect(Collectors.toList());
    }

    // 🆕 Get order history for a user
    @GetMapping("/{userId}/orders")
    public List<Order> getUserOrders(@PathVariable Long userId) {
        return orderRepository.findAll().stream()
                .filter(o -> o.getSubscription().getUser().getId().equals(userId))
                .collect(Collectors.toList());
    }
}

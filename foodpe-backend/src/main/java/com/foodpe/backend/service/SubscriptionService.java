package com.foodpe.backend.service;

import com.foodpe.backend.dto.MealScanRequest;
import com.foodpe.backend.dto.ScanResponseDTO;
import com.foodpe.backend.dto.SubscriptionRequest;
import com.foodpe.backend.dto.SubscriptionResponseDTO;
import com.foodpe.backend.model.*;
import com.foodpe.backend.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
public class SubscriptionService {

    private final SubscriptionRepository subscriptionRepository;
    private final PlanRepository planRepository;
    private final UserRepository userRepository;
    private final WalletRepository walletRepository;
    private final WalletTransactionRepository walletTransactionRepository;
    private final RestaurantRepository restaurantRepository;
    private final OrderRepository orderRepository;

    public SubscriptionService(
            SubscriptionRepository subscriptionRepository,
            PlanRepository planRepository,
            UserRepository userRepository,
            WalletRepository walletRepository,
            WalletTransactionRepository walletTransactionRepository,
            RestaurantRepository restaurantRepository,
            OrderRepository orderRepository) {
        this.subscriptionRepository = subscriptionRepository;
        this.planRepository = planRepository;
        this.userRepository = userRepository;
        this.walletRepository = walletRepository;
        this.walletTransactionRepository = walletTransactionRepository;
        this.restaurantRepository = restaurantRepository;
        this.orderRepository = orderRepository;
    }

    @Transactional
    public SubscriptionResponseDTO createSubscription(SubscriptionRequest dto) {
        User user = userRepository.findById(dto.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found"));

        Plan plan = planRepository.findById(dto.getPlanId())
                .orElseThrow(() -> new RuntimeException("Plan not found"));

        Wallet wallet = walletRepository.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("Wallet not found for user"));

        if (wallet.getBalance().compareTo(plan.getPrice()) < 0) {
            throw new RuntimeException("Insufficient wallet balance");
        }

        // 1. Deduct from wallet
        wallet.setBalance(wallet.getBalance().subtract(plan.getPrice()));
        wallet.setLastUpdated(java.time.LocalDateTime.now());
        walletRepository.save(wallet);

        // 2. Record wallet transaction
        WalletTransaction txn = new WalletTransaction();
        txn.setWallet(wallet);
        txn.setAmount(plan.getPrice());
        txn.setType(TransactionType.DEBIT);
        txn.setDescription("Subscribed to " + plan.getName());
        txn.setTimestamp(LocalDateTime.now());
        walletTransactionRepository.save(txn);

        // 3. Create subscription
        Subscription subscription = new Subscription();
        subscription.setUser(user);
        subscription.setPlan(plan);
        subscription.setStatus(SubscriptionStatus.ACTIVE);
        subscription.setStartDate(LocalDate.now());
        subscription.setEndDate(LocalDate.now().plusDays(plan.getDurationInDays()));
        subscription.setRemainingMeals(plan.getMealCount());
        subscription.setMealsUsedToday(0);
        subscription.setPrice(plan.getPrice());

        return new SubscriptionResponseDTO(subscriptionRepository.save(subscription));
    }

    // --- Business Logic Moved from Controller ---

    /**
     * Pauses the subscription, preventing meal scans until resumed.
     */
    @Transactional
    public Subscription pauseSubscription(Long id) {
        Subscription subscription = subscriptionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Subscription not found with id: " + id));
        subscription.setStatus(SubscriptionStatus.PAUSED);
        return subscriptionRepository.save(subscription);
    }

    /**
     * Resumes a paused subscription.
     */
    @Transactional
    public Subscription resumeSubscription(Long id) {
        Subscription subscription = subscriptionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Subscription not found with id: " + id));
        subscription.setStatus(SubscriptionStatus.ACTIVE);
        return subscriptionRepository.save(subscription);
    }

    /**
     * Cancels the subscription and processes a 50% refund to the user's wallet.
     */
    @Transactional
    public Subscription cancelSubscription(Long id) {
        Subscription subscription = subscriptionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Subscription not found with id: " + id));

        subscription.setStatus(SubscriptionStatus.CANCELLED);

        if (subscription.getPrice() == null || subscription.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
            // Cannot refund if price is invalid, just cancel the subscription status
            return subscriptionRepository.save(subscription);
        }

        Wallet wallet = walletRepository.findByUserId(subscription.getUser().getId())
                .orElseThrow(() -> new RuntimeException("Wallet not found for user"));

        // Refund = 50% of subscription price
        BigDecimal refundAmount = subscription.getPrice().divide(BigDecimal.valueOf(2));

        // Add refund back to wallet
        wallet.setBalance(wallet.getBalance().add(refundAmount));
        walletRepository.save(wallet);

        // Record refund transaction
        WalletTransaction refund = new WalletTransaction();
        refund.setWallet(wallet);
        refund.setAmount(refundAmount);
        refund.setType(TransactionType.REFUND);
        refund.setDescription("Refund for cancelled FoodPe subscription");
        refund.setTimestamp(LocalDateTime.now());
        walletTransactionRepository.save(refund);

        return subscriptionRepository.save(subscription);
    }

    /**
     * Processes a meal scan request, validating subscription status and meal limits.
     */
    @Transactional
    public ScanResponseDTO scanMeal(MealScanRequest request) {
        if (request.getSubscriptionId() == null) {
            throw new RuntimeException("subscriptionId is required");
        }
        if (request.getRestaurantId() == null) {
            throw new RuntimeException("restaurantId is required");
        }
        
        // Ensure MealScanRequest has a getMealType() method to avoid null mealType
        if (request.getMealType() == null) {
             throw new RuntimeException("mealType is required in the scan request");
        }

        // Use lock to prevent double-scan issues
        Subscription subscription = subscriptionRepository.findByIdForUpdate(request.getSubscriptionId())
                .orElseThrow(() -> new RuntimeException("Subscription not found"));

        if (request.getUserId() != null && !subscription.getUser().getId().equals(request.getUserId())) {
            throw new RuntimeException("Subscription does not belong to this user");
        }

        Restaurant restaurant = restaurantRepository.findById(request.getRestaurantId())
                .orElseThrow(() -> new RuntimeException("Restaurant not found"));

        // Assuming isVerified() method exists on Restaurant model
        if (!restaurant.isVerified()) {
            throw new RuntimeException("This restaurant is not verified. Meal scan not allowed.");
        }

        LocalDate today = LocalDate.now();

        if (subscription.getStatus() != SubscriptionStatus.ACTIVE ||
                (subscription.getStartDate() != null && subscription.getStartDate().isAfter(today)) ||
                (subscription.getEndDate() != null && subscription.getEndDate().isBefore(today))) {
            throw new RuntimeException("Subscription is not active or expired");
        }

        int mealsUsedToday = (subscription.getMealsUsedToday() == null) ? 0 : subscription.getMealsUsedToday();
        int remainingMeals = (subscription.getRemainingMeals() == null) ? 0 : subscription.getRemainingMeals();

        // Daily reset check
        if (subscription.getLastMealDate() == null || subscription.getLastMealDate().isBefore(today)) {
            mealsUsedToday = 0;
            subscription.setMealsUsedToday(0);
            subscription.setLastMealDate(today);
        }

        if (mealsUsedToday >= 1) { // Hard-coded daily limit of 1
            throw new RuntimeException("Daily meal limit reached (1 per day). Try again tomorrow.");
        }

        if (remainingMeals <= 0) {
            throw new RuntimeException("No meals remaining in subscription");
        }

        // 1. Deduct meal
        subscription.setRemainingMeals(remainingMeals - 1);
        subscription.setMealsUsedToday(mealsUsedToday + 1);
        subscription.setLastMealDate(today);
        subscriptionRepository.save(subscription);

        // 2. Record Order
        Order order = new Order();
        order.setSubscription(subscription);
        order.setRestaurant(restaurant);
        order.setUser(subscription.getUser());
        order.setOrderTime(LocalDateTime.now());
        order.setStatus(OrderStatus.COMPLETED); // Subscription redemptions are instantly completed
        order.setOwnerVerified(false); // Restaurant verification needed later

        // ✅ FIXES: Populating formerly null columns
        order.setMealType(request.getMealType());
        order.setTotalAmount(BigDecimal.ZERO); // Meal is paid for by the subscription
        order.setPaymentMethod("SUBSCRIPTION_REDEMPTION");

        orderRepository.save(order);

        // 3. Return DTO
        return new ScanResponseDTO(
            order.getId(),
            subscription.getId(),
            restaurant.getId(),
            restaurant.getName(),
            subscription.getRemainingMeals(),
            subscription.getMealsUsedToday(),
            "Meal successfully redeemed at " + restaurant.getName()
        );
    }
}

package com.foodpe.backend.service;

import com.foodpe.backend.dto.MealScanRequest;
import com.foodpe.backend.dto.SubscriptionRequest;
import com.foodpe.backend.dto.SubscriptionResponseDTO;
import com.foodpe.backend.model.*;
import com.foodpe.backend.repository.*;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;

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

        // Deduct from wallet
        wallet.setBalance(wallet.getBalance().subtract(plan.getPrice()));
        wallet.setLastUpdated(java.time.LocalDateTime.now());
        walletRepository.save(wallet);

        // Record wallet transaction
        WalletTransaction txn = new WalletTransaction();
        txn.setWallet(wallet);
        txn.setAmount(plan.getPrice());
        txn.setType(TransactionType.DEBIT);
        txn.setDescription("Subscribed to " + plan.getName());
        walletTransactionRepository.save(txn);

        // Create subscription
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

    // ✅ NEW: QR Scan
    @Transactional
    public ResponseEntity<?> scanMeal(MealScanRequest request) {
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

        // Deduct meal
        subscription.setRemainingMeals(remainingMeals - 1);
        subscription.setMealsUsedToday(mealsUsedToday + 1);
        subscription.setLastMealDate(today);
        subscriptionRepository.save(subscription);

        // Record Order
        Order order = new Order();
        order.setSubscription(subscription);
        order.setRestaurant(restaurant);
        order.setOrderTime(LocalDateTime.now());
        order.setStatus(OrderStatus.SUCCESS);
        orderRepository.save(order);

        // ✅ Response to user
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
}

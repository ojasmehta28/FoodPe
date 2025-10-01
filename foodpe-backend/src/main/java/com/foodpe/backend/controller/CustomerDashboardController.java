package com.foodpe.backend.controller;

import com.foodpe.backend.model.Subscription;
import com.foodpe.backend.model.User;
import com.foodpe.backend.model.Wallet;
import com.foodpe.backend.repository.OrderRepository;
import com.foodpe.backend.repository.SubscriptionRepository;
import com.foodpe.backend.repository.UserRepository;
import com.foodpe.backend.repository.WalletRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/customer")
public class CustomerDashboardController {

    private final UserRepository userRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final OrderRepository orderRepository;
    private final WalletRepository walletRepository;

    public CustomerDashboardController(UserRepository userRepository,
                                       SubscriptionRepository subscriptionRepository,
                                       OrderRepository orderRepository,
                                       WalletRepository walletRepository) {
        this.userRepository = userRepository;
        this.subscriptionRepository = subscriptionRepository;
        this.orderRepository = orderRepository;
        this.walletRepository = walletRepository;
    }

    @GetMapping("/profile/{userId}")
    public ResponseEntity<?> getProfile(@PathVariable Long userId) {
        User user = userRepository.findById(userId).orElseThrow();
        return ResponseEntity.ok(user);
    }

    @GetMapping("/subscriptions/{userId}")
    public List<Subscription> getSubscriptions(@PathVariable Long userId) {
        return subscriptionRepository.findAll().stream()
                .filter(s -> s.getUser().getId().equals(userId))
                .toList();
    }

    @GetMapping("/orders/{userId}")
    public ResponseEntity<?> getOrders(@PathVariable Long userId) {
        return ResponseEntity.ok(
                orderRepository.findAll().stream()
                        .filter(o -> o.getSubscription() != null && o.getSubscription().getUser() != null &&
                                o.getSubscription().getUser().getId().equals(userId))
                        .toList()
        );
    }

    @GetMapping("/wallet/{userId}")
    public ResponseEntity<?> getWallet(@PathVariable Long userId) {
        Wallet wallet = walletRepository.findByUserId(userId).orElse(null);
        return ResponseEntity.ok(wallet);
    }
}

package com.foodpe.backend.controller;

import com.foodpe.backend.model.Subscription;
import com.foodpe.backend.model.User;
import com.foodpe.backend.model.Wallet;
import com.foodpe.backend.repository.OrderRepository;
import com.foodpe.backend.repository.SubscriptionRepository;
import com.foodpe.backend.repository.UserRepository;
import com.foodpe.backend.repository.WalletRepository;
import com.foodpe.backend.repository.WalletTransactionRepository;
import com.foodpe.backend.dto.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.data.domain.PageRequest;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.HashMap;
import java.util.Optional;

import java.util.List;
import java.util.stream.Collectors; // Added import for Collectors

@RestController
@RequestMapping("/api/customer")
public class CustomerDashboardController {

    private final UserRepository userRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final OrderRepository orderRepository;
    private final WalletRepository walletRepository;
    private final WalletTransactionRepository walletTransactionRepository;

    public CustomerDashboardController(UserRepository userRepository,
                                       SubscriptionRepository subscriptionRepository,
                                       OrderRepository orderRepository,
                                       WalletRepository walletRepository,
                                       WalletTransactionRepository walletTransactionRepository) {
        this.userRepository = userRepository;
        this.subscriptionRepository = subscriptionRepository;
        this.orderRepository = orderRepository;
        this.walletRepository = walletRepository;
        this.walletTransactionRepository = walletTransactionRepository;
    }

    // ✅ Profile
    @GetMapping("/profile/{userId}")
    public ResponseEntity<CustomerProfileDTO> getProfile(@PathVariable Long userId) {
        User user = userRepository.findById(userId).orElseThrow();
        return ResponseEntity.ok(new CustomerProfileDTO(user));
    }

    // ✅ Subscriptions
    @GetMapping("/subscriptions/{userId}")
    public ResponseEntity<SubscriptionDashboardDTO> getSubscriptions(@PathVariable Long userId) {
        List<Subscription> subs = subscriptionRepository.findByUserId(userId);
        return ResponseEntity.ok(new SubscriptionDashboardDTO(subs));
    }

    // ✅ Orders (Uses the new OrderResponseDTO(Order) constructor)
    @GetMapping("/orders/{userId}")
    public ResponseEntity<List<OrderResponseDTO>> getOrders(@PathVariable Long userId) {
        List<OrderResponseDTO> orders = orderRepository.findByUserId(userId)
                .stream()
                .map(OrderResponseDTO::new) // Fix applied here by adding the constructor to DTO
                .toList();
        return ResponseEntity.ok(orders);
    }

    // ✅ Wallet Balance
    @GetMapping("/wallet/{userId}")
    public ResponseEntity<WalletResponseDTO> getWallet(@PathVariable Long userId) {
        Wallet wallet = walletRepository.findByUserId(userId).orElseThrow();
        return ResponseEntity.ok(new WalletResponseDTO(wallet));
    }

    // ✅ Wallet Transactions (paginated)
    @GetMapping("/wallet/{userId}/transactions")
    public ResponseEntity<List<WalletTransactionDTO>> getWalletTransactions(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(
                walletTransactionRepository.findByWalletUserId(userId, PageRequest.of(page, size))
                        .map(WalletTransactionDTO::new)
                        .toList()
        );
    }
}

package com.foodpe.backend.controller;

import com.foodpe.backend.model.*;
import com.foodpe.backend.repository.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;

@RestController
@RequestMapping("/api/wallet-payments")
public class WalletPaymentController {

    private final WalletRepository walletRepository;
    private final WalletTransactionRepository walletTransactionRepository;
    private final SubscriptionRepository subscriptionRepository;

    public WalletPaymentController(WalletRepository walletRepository,
                                   WalletTransactionRepository walletTransactionRepository,
                                   SubscriptionRepository subscriptionRepository) {
        this.walletRepository = walletRepository;
        this.walletTransactionRepository = walletTransactionRepository;
        this.subscriptionRepository = subscriptionRepository;
    }

    /**
     * Pay for subscription using wallet balance
     */
    @PostMapping("/pay")
    public ResponseEntity<?> payWithWallet(@RequestParam Long userId,
                                           @RequestParam Long subscriptionId,
                                           @RequestParam BigDecimal amount) {
        Wallet wallet = walletRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Wallet not found for user"));

        if (wallet.getBalance() .compareTo(amount)< 0) {
            return ResponseEntity.badRequest().body("Insufficient wallet balance");
        }

        Subscription subscription = subscriptionRepository.findById(subscriptionId)
                .orElseThrow(() -> new RuntimeException("Subscription not found"));

        // Deduct from wallet
        wallet.setBalance(wallet.getBalance() .subtract(amount));
        walletRepository.save(wallet);

        // Record wallet transaction
        WalletTransaction txn = new WalletTransaction();
        txn.setWallet(wallet);
        txn.setAmount(amount);
        txn.setType(TransactionType.DEBIT);
        txn.setDescription("Payment for subscription " + subscriptionId);
        walletTransactionRepository.save(txn);

        // Update subscription meals
        subscription.setRemainingMeals(20); // Example: default 20 meals per subscription
        subscription.setLastMealDate(LocalDate.now());
        subscription.setMealsUsedToday(0);
        subscriptionRepository.save(subscription);

        HashMap<String, Object> response = new HashMap<>();
        response.put("message", "Payment successful & subscription activated");
        response.put("walletBalance", wallet.getBalance());
        response.put("subscriptionId", subscription.getId());
        response.put("remainingMeals", subscription.getRemainingMeals());

        return ResponseEntity.ok(response);
    }
}

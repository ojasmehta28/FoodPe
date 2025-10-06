package com.foodpe.backend.service;

import com.foodpe.backend.dto.WalletTransactionDTO;
import com.foodpe.backend.exception.ResourceNotFoundException;
import com.foodpe.backend.model.*;
import com.foodpe.backend.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional; // Use Spring's Transactional

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Handles all wallet-related operations:
 *  - creating wallet if missing,
 *  - adding or deducting balance,
 *  - fetching balance & transaction history.
 * ALL CORE LOGIC is here, not in the Controllers.
 */
@Service
public class WalletService {

    @Autowired
    private WalletRepository walletRepository;

    @Autowired
    private WalletTransactionRepository walletTransactionRepository;

    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private SubscriptionRepository subscriptionRepository;

    /**
     * Retrieves an existing wallet or creates a new one for the given user.
     */
    public Wallet getOrCreateWallet(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + userId));

        return walletRepository.findByUserId(userId)
                .orElseGet(() -> walletRepository.save(new Wallet(user)));
    }

    /**
     * Adds money to the user's wallet (Top-up logic).
     */
    @Transactional
    public WalletTransactionDTO addMoney(Long userId, BigDecimal amount, String description) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }

        Wallet wallet = getOrCreateWallet(userId);
        wallet.setBalance(wallet.getBalance().add(amount));
        wallet.setLastUpdated(LocalDateTime.now());
        walletRepository.save(wallet);

        // record credit transaction
        WalletTransaction txn = new WalletTransaction();
        txn.setWallet(wallet);
        txn.setAmount(amount); 
        txn.setType(TransactionType.CREDIT);
        txn.setTimestamp(LocalDateTime.now());
        txn.setDescription(description != null ? description : "Wallet Top-up");

        WalletTransaction savedTxn = walletTransactionRepository.save(txn);
        return new WalletTransactionDTO(savedTxn);
    }

    /**
     * Deducts money for a purchase/order (Core payment method).
     */
    @Transactional
    public WalletTransactionDTO deductMoney(Long userId, BigDecimal amount, String description) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }

        Wallet wallet = walletRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Wallet not found for user ID: " + userId));

        if (wallet.getBalance().compareTo(amount) < 0) {
            throw new IllegalStateException("Insufficient wallet balance");
        }

        wallet.setBalance(wallet.getBalance().subtract(amount));
        wallet.setLastUpdated(LocalDateTime.now());
        walletRepository.save(wallet);

        // record debit transaction
        WalletTransaction txn = new WalletTransaction();
        txn.setWallet(wallet);
        txn.setAmount(amount.negate()); 
        txn.setType(TransactionType.DEBIT);
        txn.setTimestamp(LocalDateTime.now());
        txn.setDescription(description != null ? description : "Payment deducted");

        WalletTransaction savedTxn = walletTransactionRepository.save(txn);
        return new WalletTransactionDTO(savedTxn);
    }
    
    /**
     * Executes the payment and updates the corresponding subscription.
     */
    @Transactional
    public Subscription payForSubscription(Long userId, Long subscriptionId, BigDecimal amount) {
        // 1. Deduct money (This method handles balance checks and transaction logging)
        deductMoney(userId, amount, "Payment for subscription " + subscriptionId);

        // 2. Update subscription meals and status
        Subscription subscription = subscriptionRepository.findById(subscriptionId)
                .orElseThrow(() -> new ResourceNotFoundException("Subscription not found with ID: " + subscriptionId));

        // Note: Logic here assumes you are paying for an EXISTING subscription to renew/top up.
        // If this is for a NEW subscription, the logic should create the subscription here.
        subscription.setRemainingMeals(subscription.getRemainingMeals() + 20); // Example: add 20 meals
        subscription.setLastMealDate(LocalDate.now());
        subscription.setMealsUsedToday(0);
        subscription.setStatus(SubscriptionStatus.ACTIVE); // Assuming you have this Enum

        return subscriptionRepository.save(subscription);
    }

    /**
     * Returns paginated transaction history for a user.
     */
    public List<WalletTransactionDTO> getTransactions(Long userId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("timestamp").descending());
        Page<WalletTransaction> txns = walletTransactionRepository.findByWalletUserId(userId, pageable);
        return txns.stream().map(WalletTransactionDTO::new).collect(Collectors.toList());
    }

    /**
     * Returns current wallet entity (not just balance).
     */
    public Wallet getWalletEntity(Long userId) {
        return getOrCreateWallet(userId);
    }
    
    /**
     * Returns current wallet balance.
     */
    public BigDecimal getBalance(Long userId) {
        Wallet wallet = getOrCreateWallet(userId);
        return wallet.getBalance();
    }
}

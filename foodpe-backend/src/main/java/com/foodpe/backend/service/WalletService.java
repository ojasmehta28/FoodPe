package com.foodpe.backend.service;

import com.foodpe.backend.dto.WalletTransactionDTO;
import com.foodpe.backend.exception.ResourceNotFoundException;
import com.foodpe.backend.model.*;
import com.foodpe.backend.repository.*;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Handles all wallet-related operations:
 *  - creating wallet if missing,
 *  - adding or deducting balance,
 *  - fetching balance & transaction history.
 */
@Service
public class WalletService {

    @Autowired
    private WalletRepository walletRepository;

    @Autowired
    private WalletTransactionRepository walletTransactionRepository;

    @Autowired
    private UserRepository userRepository;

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
     * Adds money to the user's wallet.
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
        txn.setAmount(amount);  // positive for credit
        txn.setType(TransactionType.CREDIT);
        txn.setTimestamp(LocalDateTime.now());
        txn.setDescription(description != null ? description : "Wallet Top-up");

        walletTransactionRepository.save(txn);
        return new WalletTransactionDTO(txn);
    }

    /**
     * Deducts money for a purchase/order.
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
        txn.setAmount(amount.negate());  // negative for debit
        txn.setType(TransactionType.DEBIT);
        txn.setTimestamp(LocalDateTime.now());
        txn.setDescription(description != null ? description : "Payment deducted");

        walletTransactionRepository.save(txn);
        return new WalletTransactionDTO(txn);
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
     * Returns current wallet balance.
     */
    public BigDecimal getBalance(Long userId) {
        Wallet wallet = getOrCreateWallet(userId);
        return wallet.getBalance();
    }
}

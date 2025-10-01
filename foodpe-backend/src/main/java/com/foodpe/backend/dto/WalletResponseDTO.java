package com.foodpe.backend.dto;

import com.foodpe.backend.model.Wallet;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive; // Added for robustness

public class WalletResponseDTO {
    @NotNull(message = "walletId is required")
    @Positive(message = "walletId must be positive") // Added
    private Long walletId;
    
    @NotNull(message = "userId is required")
    @Positive(message = "userId must be positive") // Added
    private Long userId;
    
    @NotNull(message = "balance is required")
    private BigDecimal balance;
    
    @NotNull(message = "lastUpdated is required")
    private LocalDateTime lastUpdated;

    // Default constructor for Jackson
    public WalletResponseDTO() {} 

    // Constructor to convert the Wallet Entity into a DTO (Fix for Controller)
    public WalletResponseDTO(Wallet wallet) {
        this.walletId = wallet.getId();
        // Assuming User object exists on Wallet entity for ID retrieval
        this.userId = wallet.getUser().getId(); 
        this.balance = wallet.getBalance();
        this.lastUpdated = wallet.getLastUpdated();
    }
    
    // Original fields constructor (kept for completeness)
    public WalletResponseDTO(Long walletId, Long userId, BigDecimal balance, LocalDateTime lastUpdated) {
        this.walletId = walletId;
        this.userId = userId;
        this.balance = balance;
        this.lastUpdated = lastUpdated;
    }

    // --- Getters ---
    public Long getWalletId() {
        return walletId;
    }

    public Long getUserId() {
        return userId;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public LocalDateTime getLastUpdated() {
        return lastUpdated;
    }
}

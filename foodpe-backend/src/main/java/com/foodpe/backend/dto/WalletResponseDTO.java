package com.foodpe.backend.dto;

import java.time.LocalDateTime;

public class WalletResponseDTO {
    private Long walletId;
    private Long userId;
    private Double balance;
    private LocalDateTime lastUpdated;

    public WalletResponseDTO(Long walletId, Long userId, Double balance, LocalDateTime lastUpdated) {
        this.walletId = walletId;
        this.userId = userId;
        this.balance = balance;
        this.lastUpdated = lastUpdated;
    }

    public Long getWalletId() {
        return walletId;
    }

    public Long getUserId() {
        return userId;
    }

    public Double getBalance() {
        return balance;
    }

    public LocalDateTime getLastUpdated() {
        return lastUpdated;
    }
}

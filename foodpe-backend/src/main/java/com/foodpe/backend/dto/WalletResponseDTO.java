package com.foodpe.backend.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class WalletResponseDTO {
    private Long walletId;
    private Long userId;
    private BigDecimal balance;
    private LocalDateTime lastUpdated;

    public WalletResponseDTO(Long walletId, Long userId, BigDecimal balance, LocalDateTime lastUpdated) {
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

    public BigDecimal getBalance() {
        return balance;
    }

    public LocalDateTime getLastUpdated() {
        return lastUpdated;
    }
}

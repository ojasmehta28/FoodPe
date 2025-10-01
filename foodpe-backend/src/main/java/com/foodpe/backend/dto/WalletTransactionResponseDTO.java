package com.foodpe.backend.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class WalletTransactionResponseDTO {
    private Long id;
    private BigDecimal amount;
    private String type; // CREDIT / DEBIT / REFUND
    private String description;
    private LocalDateTime timestamp;

    public WalletTransactionResponseDTO(Long id, BigDecimal amount, String type, String description, LocalDateTime timestamp) {
        this.id = id;
        this.amount = amount;
        this.type = type;
        this.description = description;
        this.timestamp = timestamp;
    }

    public Long getId() { return id; }
    public BigDecimal getAmount() { return amount; }
    public String getType() { return type; }
    public String getDescription() { return description; }
    public LocalDateTime getTimestamp() { return timestamp; }
}

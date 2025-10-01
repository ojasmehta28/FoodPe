package com.foodpe.backend.dto;

import com.foodpe.backend.model.WalletTransaction;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import jakarta.validation.constraints.Positive;

public class WalletTransactionDTO {
    @Positive(message = "transactionId must be positive") // Added
    private Long transactionId;
    
    private BigDecimal amount;
    private String type; // "CREDIT" or "DEBIT"
    private LocalDateTime timestamp;
    private String description;

    // Default constructor for Jackson
    public WalletTransactionDTO() {}

    // Constructor to convert the WalletTransaction Entity into a DTO (Fix for Controller)
    public WalletTransactionDTO(WalletTransaction transaction) {
        this.transactionId = transaction.getId();
        this.amount = transaction.getAmount();
        // Convert enum to String for DTO
        this.type = transaction.getType().name(); 
        this.timestamp = transaction.getTimestamp();
        this.description = transaction.getDescription();
    }

    // Original fields constructor (kept for completeness)
    public WalletTransactionDTO(Long transactionId,
                                 BigDecimal amount,
                                 String type,
                                 LocalDateTime timestamp,
                                 String description) {
        this.transactionId = transactionId;
        this.amount = amount;
        this.type = type;
        this.timestamp = timestamp;
        this.description = description;
    }

    // --- Getters ---
    public Long getTransactionId() { return transactionId; }
    public BigDecimal getAmount() { return amount; }
    public String getType() { return type; }
    public LocalDateTime getTimestamp() { return timestamp; }
    public String getDescription() { return description; }
}

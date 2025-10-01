package com.foodpe.backend.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Represents a single entry in the wallet ledger.
 * Uses signed amounts: Positive for CREDIT (money in), Negative for DEBIT (money out).
 * This is the standard practice for financial ledgers, simplifying balance calculation.
 */
@Entity
public class WalletTransaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Eager loading for Wallet is fine here, but changed to LAZY for efficiency.
    @ManyToOne(fetch = FetchType.LAZY) 
    @JoinColumn(name = "wallet_id", nullable = false)
    private Wallet wallet;

    // Signed Amount: positive for credit, negative for debit
    @Column(precision = 10, scale = 2, nullable = false)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TransactionType type; // CREDIT or DEBIT (redundant but useful for filtering/reporting)

    @Column(nullable = false)
    private LocalDateTime timestamp;

    private String description; // e.g., "Subscription purchase", "Wallet Top-up"

    public WalletTransaction() {
        this.timestamp = LocalDateTime.now();
    }

    // --- Getters & Setters ---
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Wallet getWallet() { return wallet; }
    public void setWallet(Wallet wallet) { this.wallet = wallet; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public TransactionType getType() { return type; }
    public void setType(TransactionType type) { this.type = type; }

    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}

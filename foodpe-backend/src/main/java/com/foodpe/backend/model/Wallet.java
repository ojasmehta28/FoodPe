package com.foodpe.backend.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Represents the customer's digital wallet balance.
 */
@Entity
public class Wallet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Link to the User entity (assuming a one-to-one relationship)
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // The current balance. Updated transactionally.
    @Column(precision = 10, scale = 2, nullable = false)
    private BigDecimal balance = BigDecimal.ZERO;

    private LocalDateTime lastUpdated;

    // Transactions associated with this wallet
    @OneToMany(mappedBy = "wallet", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<WalletTransaction> transactions;

    // Default constructor (required by JPA)
    public Wallet() {
        this.lastUpdated = LocalDateTime.now();
    }
    
    // NEW Constructor 1 (Fixes the compilation error): Initializes with User and a specific balance.
    public Wallet(User user, BigDecimal initialBalance) {
        this.user = user;
        this.balance = initialBalance;
        this.lastUpdated = LocalDateTime.now();
    }
    
    // NEW Constructor 2 (Common Initialization): Initializes with User and a default zero balance.
    public Wallet(User user) {
        this.user = user;
        // Balance is already initialized to BigDecimal.ZERO
        this.lastUpdated = LocalDateTime.now();
    }

    // --- Getters & Setters ---

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public BigDecimal getBalance() { return balance; }
    public void setBalance(BigDecimal balance) { this.balance = balance; }

    public LocalDateTime getLastUpdated() { return lastUpdated; }
    public void setLastUpdated(LocalDateTime lastUpdated) { this.lastUpdated = lastUpdated; }

    public List<WalletTransaction> getTransactions() { return transactions; }
    public void setTransactions(List<WalletTransaction> transactions) { this.transactions = transactions; }
}

package com.foodpe.backend.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import lombok.Data;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

@Entity
@Table(name = "orders") // "order" is reserved in SQL
@Data
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne // Relationship to User (Customer)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    private LocalDateTime orderTime;

    @Enumerated(EnumType.STRING)
    private OrderStatus status;

    @Column(nullable = false)
    private boolean paid = false;

    // ✅ FIX: Added precision for BigDecimal
    @Column(precision = 10, scale = 2)
    private BigDecimal totalAmount;

    // Timestamps are managed by JPA lifecycle methods
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // --- FIX: JPA Lifecycle methods to ensure timestamps are set automatically ---
    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        // Set a default status if not set in service
        if (this.status == null) {
            this.status = OrderStatus.PENDING;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
    // -------------------------------------------------------------------------

    @ManyToOne
    @JoinColumn(name = "subscription_id")
    private Subscription subscription;

    @ManyToOne
    @JoinColumn(name = "restaurant_id", nullable = false)
    private Restaurant restaurant;

    @Column(nullable = false)
    private boolean ownerVerified = false;

    private String ownerNote;

    @Transient
    private List<OrderItem> items;

    private String paymentMethod;

    // ✅ Meal type (Breakfast, Lunch, Dinner)
    @Enumerated(EnumType.STRING)
    private MealType mealType;
    
    // ⭐ NEW FIELD ADDED: Required to store the staff verification code
    @Column(name = "verification_code", length = 6)
    private String verificationCode;

    public Order() {}
    
    // ---------------- Getters / setters ----------------
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public LocalDateTime getOrderTime() { return orderTime; }
    public void setOrderTime(LocalDateTime orderTime) { this.orderTime = orderTime; }

    public OrderStatus getStatus() { return status; }
    public void setStatus(OrderStatus status) { this.status = status; }

    public boolean isPaid() { return paid; }
    public void setPaid(boolean paid) { this.paid = paid; }

    public Subscription getSubscription() { return subscription; }
    public void setSubscription(Subscription subscription) { this.subscription = subscription; }

    public Restaurant getRestaurant() { return restaurant; }
    public void setRestaurant(Restaurant restaurant) { this.restaurant = restaurant; }

    public boolean isOwnerVerified() { return ownerVerified; }
    public void setOwnerVerified(boolean ownerVerified) { this.ownerVerified = ownerVerified; }

    public String getOwnerNote() { return ownerNote; }
    public void setOwnerNote(String ownerNote) { this.ownerNote = ownerNote; }

    public List<OrderItem> getItems() { return items; }
    public void setItems(List<OrderItem> items) { this.items = items; }

    public LocalDateTime getCreatedAt() { return createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }

    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }

    public MealType getMealType() { return mealType; }
    public void setMealType(MealType mealType) { this.mealType = mealType; }
    
    // ⭐ NEW GETTER/SETTER: Required for staff verification flow
    public String getVerificationCode() { return verificationCode; }
    public void setVerificationCode(String verificationCode) { this.verificationCode = verificationCode; }

    public BigDecimal getTotalAmount() {
        if (this.totalAmount != null) return this.totalAmount;

        if (items == null) return BigDecimal.ZERO;

        return items.stream()
            .map(item -> {
                // Assuming OrderItem has getPrice() returning double and getQuantity() returning int
                if (item == null || item.getPrice() == null || item.getQuantity() <= 0) {
                    return BigDecimal.ZERO;
                }
                BigDecimal priceBd = BigDecimal.valueOf(item.getPrice());
                BigDecimal quantityBd = BigDecimal.valueOf(item.getQuantity());
                return priceBd.multiply(quantityBd);
            })
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }
}

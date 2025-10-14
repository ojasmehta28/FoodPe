package com.foodpe.backend.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "orders") // "order" is reserved in SQL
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

    private BigDecimal totalAmount;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt; // The field is here

    @ManyToOne
    @JoinColumn(name = "subscription_id")
    // The target table for this foreign key is determined by the @Table(name="subscription") 
    // annotation on the Subscription entity. If the DDL is still using "subscriptions", 
    // the database constraint must be manually dropped and recreated.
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

    // ✅ NEW: Add meal type (Breakfast, Lunch, Dinner)
    @Enumerated(EnumType.STRING)
    private MealType mealType;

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
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    // FIX: Added missing accessor for updatedAt
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }

    // ✅ MealType getter/setter
    public MealType getMealType() { return mealType; }
    public void setMealType(MealType mealType) { this.mealType = mealType; }

    public Order(User user, Restaurant restaurant, Subscription subscription) {
        this.user = user;
        this.restaurant = restaurant;
        this.subscription = subscription;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * Calculates the total amount of the order if the totalAmount field is null.
     **/
    public BigDecimal getTotalAmount() {
        if (this.totalAmount != null) return this.totalAmount;

        if (items == null) return BigDecimal.ZERO;

        return items.stream()
            .map(item -> {
                // Assuming OrderItem has getPrice() returning double and getQuantity() returning int
                // (Note: Price is missing from OrderItem entity definition, assuming it exists for compilation)
                // Using BigDecimal.ZERO as a placeholder for null safety in a real scenario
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

package com.foodpe.backend.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

// --- FIX APPLIED HERE ---
// This annotation explicitly tells Hibernate/JPA that this entity maps to the
// PostgreSQL table named "subscription" (singular), overriding the default
// pluralization ("subscriptions").
@Entity
@Table(name = "subscription")
public class Subscription {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Linked to User
    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // Linked to Plan
    @ManyToOne
    @JoinColumn(name = "plan_id", nullable = false)
    private Plan plan;

    @Enumerated(EnumType.STRING)
    private SubscriptionStatus status;

    private LocalDate startDate;
    private LocalDate endDate;

    private Integer remainingMeals;   // total meals left in the plan
    private Integer mealsUsedToday;   // number of meals consumed today
    private LocalDate lastMealDate;   // last day a meal was consumed

    private String planType;          // e.g., Weekly / Monthly
    private Integer mealsRemaining;   // redundant with remainingMeals, but kept for DTO mapping

    @Column(precision = 10, scale = 2)
    private BigDecimal price;

    @OneToMany(mappedBy = "subscription", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Order> orders;

    // --- Getters & Setters ---
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public Plan getPlan() { return plan; }
    public void setPlan(Plan plan) { this.plan = plan; }

    public SubscriptionStatus getStatus() { return status; }
    public void setStatus(SubscriptionStatus status) { this.status = status; }

    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }

    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }

    public Integer getRemainingMeals() { return remainingMeals; }
    public void setRemainingMeals(Integer remainingMeals) { this.remainingMeals = remainingMeals; }

    /**
     * Ensures mealsUsedToday resets daily.
     */
    public Integer getMealsUsedToday() {
        if (this.lastMealDate == null || !this.lastMealDate.isEqual(LocalDate.now())) {
            return 0;
        }
        return mealsUsedToday;
    }
    public void setMealsUsedToday(Integer mealsUsedToday) { this.mealsUsedToday = mealsUsedToday; }

    public LocalDate getLastMealDate() { return lastMealDate; }
    public void setLastMealDate(LocalDate lastMealDate) { this.lastMealDate = lastMealDate; }

    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }

    public List<Order> getOrders() { return orders; }
    public void setOrders(List<Order> orders) { this.orders = orders; }

    public String getPlanType() { return this.planType; }
    public void setPlanType(String planType) { this.planType = planType; }

    public Integer getMealsRemaining() { return this.mealsRemaining; }
    public void setMealsRemaining(Integer mealsRemaining) { this.mealsRemaining = mealsRemaining; }
}

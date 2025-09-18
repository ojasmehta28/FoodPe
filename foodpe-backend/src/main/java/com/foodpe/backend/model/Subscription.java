package com.foodpe.backend.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.List;

@Entity
public class Subscription {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ✅ Only linked to User, not Restaurant
    @ManyToOne
    private User user;

    @Enumerated(EnumType.STRING)
    private SubscriptionStatus status;

    private String planType;        // e.g. "20-meals", "Monthly"
    private LocalDate startDate;
    private LocalDate endDate;

    private Integer remainingMeals;
    private Integer mealsUsedToday;
    private LocalDate lastMealDate;

    private Double price;

    // ✅ Orders still connected
    @OneToMany(mappedBy = "subscription", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Order> orders;

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public SubscriptionStatus getStatus() { return status; }
    public void setStatus(SubscriptionStatus status) { this.status = status; }

    public String getPlanType() { return planType; }
    public void setPlanType(String planType) { this.planType = planType; }

    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }

    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }

    public Integer getRemainingMeals() { return remainingMeals; }
    public void setRemainingMeals(Integer remainingMeals) { this.remainingMeals = remainingMeals; }

    public Integer getMealsUsedToday() { return mealsUsedToday; }
    public void setMealsUsedToday(Integer mealsUsedToday) { this.mealsUsedToday = mealsUsedToday; }

    public LocalDate getLastMealDate() { return lastMealDate; }
    public void setLastMealDate(LocalDate lastMealDate) { this.lastMealDate = lastMealDate; }

    public Double getPrice() { return price; }
    public void setPrice(Double price) { this.price = price; }

    public List<Order> getOrders() { return orders; }
    public void setOrders(List<Order> orders) { this.orders = orders; }
}

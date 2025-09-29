package com.foodpe.backend.dto;

import com.foodpe.backend.model.Subscription;
import com.foodpe.backend.model.SubscriptionStatus;

import java.math.BigDecimal;
import java.time.LocalDate;

public class SubscriptionResponseDTO {
    private Long id;
    private Long userId;
    private Long planId;
    private SubscriptionStatus status;
    private LocalDate startDate;
    private LocalDate endDate;
    private Integer remainingMeals;
    private BigDecimal price;

    public SubscriptionResponseDTO(Subscription subscription) {
        this.id = subscription.getId();
        this.userId = subscription.getUser().getId();
        this.planId = subscription.getPlan().getId();
        this.status = subscription.getStatus();
        this.startDate = subscription.getStartDate();
        this.endDate = subscription.getEndDate();
        this.remainingMeals = subscription.getRemainingMeals();
        this.price = subscription.getPrice();
    }

    // --- Getters & Setters ---
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public Long getPlanId() { return planId; }
    public void setPlanId(Long planId) { this.planId = planId; }

    public SubscriptionStatus getStatus() { return status; }
    public void setStatus(SubscriptionStatus status) { this.status = status; }

    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }

    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }

    public Integer getRemainingMeals() { return remainingMeals; }
    public void setRemainingMeals(Integer remainingMeals) { this.remainingMeals = remainingMeals; }

    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }
}

package com.foodpe.backend.dto;

import com.foodpe.backend.model.Subscription;
import com.foodpe.backend.model.SubscriptionStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import jakarta.validation.constraints.NotNull;

public class SubscriptionResponseDTO {
    @NotNull(message = "id is required")
    private Long id; //
    @NotNull(message = "userId is required")
    private Long userId;
    @NotNull(message = "planId is required")
    private Long planId;
    @NotNull(message = "status is required")
    private SubscriptionStatus status;
    @NotNull(message = "startDate is required")
    private LocalDate startDate; //
    @NotNull(message = "endDate is required")
    private LocalDate endDate; //
    @NotNull(message = "remainingMeals is required")
    private Integer remainingMeals; //
    @NotNull(message = "price is required")
    private BigDecimal price; //
    @NotNull(message = "mealsRemaining is required")
    private Integer mealsRemaining;
    @NotNull(message = "planType is required")
    private String planType;

    public SubscriptionResponseDTO(Subscription subscription) {
        this.id = subscription.getId();
        this.userId = subscription.getUser().getId();
        this.planId = subscription.getPlan().getId();
        this.status = subscription.getStatus();
        this.startDate = subscription.getStartDate();
        this.endDate = subscription.getEndDate();
        this.remainingMeals = subscription.getRemainingMeals();
        this.price = subscription.getPrice();
        // this.mealsRemaining = subscription.getMealsRemaining();
        this.planType = subscription.getPlanType();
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

    public Integer getMealsRemaining() { return mealsRemaining; }
    public void setMealsRemaining(Integer mealsRemaining) { this.mealsRemaining = mealsRemaining; }

    public String getPlanType() { return planType; }
    public void setPlanType(String planType) { this.planType = planType; }
}

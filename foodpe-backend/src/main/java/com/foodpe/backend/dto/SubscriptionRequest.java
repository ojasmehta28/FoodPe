package com.foodpe.backend.dto;

import java.time.LocalDate;

public class SubscriptionRequest {
    private Long userId;             // who is subscribing
    private String planType;         // e.g. "Monthly-20Meals", "Weekly-5Meals"
    private LocalDate startDate;
    private LocalDate endDate;
    private String status;           // ACTIVE, INACTIVE, etc.
    private Double price;
    private Integer mealsIncluded;   // total meals in plan

    // Getters & setters
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public String getPlanType() { return planType; }
    public void setPlanType(String planType) { this.planType = planType; }

    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }

    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Double getPrice() { return price; }
    public void setPrice(Double price) { this.price = price; }

    public Integer getMealsIncluded() { return mealsIncluded; }
    public void setMealsIncluded(Integer mealsIncluded) { this.mealsIncluded = mealsIncluded; }
}

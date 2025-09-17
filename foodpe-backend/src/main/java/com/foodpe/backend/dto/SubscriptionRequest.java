package com.foodpe.backend.dto;

import java.time.LocalDate;

public class SubscriptionRequest {
    private Long userId;
    private Long restaurantId;
    private String planType;
    private LocalDate startDate;
    private LocalDate endDate;
    private String status;
    private Double price;

    // new:
    private Integer mealsIncluded; // e.g. 20

    // Getters & setters
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public Long getRestaurantId() { return restaurantId; }
    public void setRestaurantId(Long restaurantId) { this.restaurantId = restaurantId; }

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

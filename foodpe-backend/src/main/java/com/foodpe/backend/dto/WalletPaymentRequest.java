package com.foodpe.backend.dto;

import java.math.BigDecimal;

public class WalletPaymentRequest {
    private Long userId;
    private Long restaurantId;
    private String planType;
    private BigDecimal price; // Changed from Double → BigDecimal
    private String description;  
    private Integer mealsIncluded;

    // Getters & Setters
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public Long getRestaurantId() { return restaurantId; }
    public void setRestaurantId(Long restaurantId) { this.restaurantId = restaurantId; }

    public String getPlanType() { return planType; }
    public void setPlanType(String planType) { this.planType = planType; }

    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Integer getMealsIncluded() { return mealsIncluded; }
    public void setMealsIncluded(Integer mealsIncluded) { this.mealsIncluded = mealsIncluded; }
}

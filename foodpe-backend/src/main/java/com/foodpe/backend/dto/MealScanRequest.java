package com.foodpe.backend.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class MealScanRequest {

    @NotNull(message = "userId is required")
    private Long subscriptionId;
    @NotNull(message = "restaurantId is required")
    private Long userId; 
    @NotNull(message = "restaurantId is required")
    private Long restaurantId;  

    // Getters & Setters
    public Long getSubscriptionId() { return subscriptionId; }
    public void setSubscriptionId(Long subscriptionId) { this.subscriptionId = subscriptionId; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public Long getRestaurantId() { return restaurantId; }
    public void setRestaurantId(Long restaurantId) { this.restaurantId = restaurantId; }
}
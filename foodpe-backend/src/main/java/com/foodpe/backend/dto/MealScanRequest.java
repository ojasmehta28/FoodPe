package com.foodpe.backend.dto;

public class MealScanRequest {
    private Long subscriptionId;
    private Long userId; 
    private Long restaurantId;  // Add this field for restaurant selection

    // Getters & Setters
    public Long getSubscriptionId() { return subscriptionId; }
    public void setSubscriptionId(Long subscriptionId) { this.subscriptionId = subscriptionId; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public Long getRestaurantId() { return restaurantId; }
    public void setRestaurantId(Long restaurantId) { this.restaurantId = restaurantId; }
}
package com.foodpe.backend.dto;

import jakarta.validation.constraints.NotNull;

public class QRCodeRequestDTO {
    @NotNull
    private Long userId;
    
    @NotNull
    private Long subscriptionId;

    @NotNull // REQUIRED for linking the Order to a location
    private Long restaurantId;

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    
    public Long getSubscriptionId() { return subscriptionId; }
    public void setSubscriptionId(Long subscriptionId) { this.subscriptionId = subscriptionId; }

    public Long getRestaurantId() { return restaurantId; }
    public void setRestaurantId(Long restaurantId) { this.restaurantId = restaurantId; }
}

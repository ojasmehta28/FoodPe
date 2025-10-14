package com.foodpe.backend.dto;

import com.foodpe.backend.model.MealType; // Import the MealType enum
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class MealScanRequest {

    // Subscription ID is the primary key for the scan
    @NotNull(message = "Subscription ID is required")
    private Long subscriptionId;

    // User ID is used for security verification
    @NotNull(message = "User ID is required")
    private Long userId;

    // Restaurant ID identifies the location of the scan
    @NotNull(message = "Restaurant ID is required")
    private Long restaurantId;

    // ✅ NEW: Meal type (Breakfast, Lunch, or Dinner) to be recorded in the Order
    @NotNull(message = "Meal type is required")
    private MealType mealType; 

    // Getters & Setters
    public Long getSubscriptionId() { return subscriptionId; }
    public void setSubscriptionId(Long subscriptionId) { this.subscriptionId = subscriptionId; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public Long getRestaurantId() { return restaurantId; }
    public void setRestaurantId(Long restaurantId) { this.restaurantId = restaurantId; }

    // ✅ NEW Accessors
    public MealType getMealType() { return mealType; }
    public void setMealType(MealType mealType) { this.mealType = mealType; }
}

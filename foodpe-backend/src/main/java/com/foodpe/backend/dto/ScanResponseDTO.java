package com.foodpe.backend.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.validation.constraints.NotNull;

@Data
// Removed @AllArgsConstructor because it conflicts with the explicit constructor below.
@NoArgsConstructor 
public class ScanResponseDTO {
    @NotNull(message = "orderId is required")
    private Long orderId;
    @NotNull(message = "subscriptionId is required")
    private Long subscriptionId;
    @NotNull(message = "restaurantId is required")
    private Long restaurantId;
    @NotNull(message = "restaurantName is required")
    private String restaurantName;
    @NotNull(message = "remainingMeals is required")
    private Integer remainingMeals;
    @NotNull(message = "mealsUsedToday is required")
    private Integer mealsUsedToday;
    @NotNull(message = "message is required")
    private String message;

    // We keep this explicit constructor to ensure the SubscriptionService compiles
    // correctly, even if Lombok's AllArgsConstructor isn't processed reliably.
    public ScanResponseDTO(Long orderId, Long subscriptionId, Long restaurantId, String restaurantName,
                            Integer remainingMeals, Integer mealsUsedToday, String message) {
        this.orderId = orderId;
        this.subscriptionId = subscriptionId;
        this.restaurantId = restaurantId;
        this.restaurantName = restaurantName;
        this.remainingMeals = remainingMeals;
        this.mealsUsedToday = mealsUsedToday;
        this.message = message;
    }

    // Explicit getters and setters are kept to be maximally compatible, though @Data should cover them.
    public Long getOrderId() { return orderId; }
    public void setOrderId(Long orderId) { this.orderId = orderId; }

    public Long getSubscriptionId() { return subscriptionId; }
    public void setSubscriptionId(Long subscriptionId) { this.subscriptionId = subscriptionId; }

    public Long getRestaurantId() { return restaurantId; }
    public void setRestaurantId(Long restaurantId) { this.restaurantId = restaurantId; }

    public String getRestaurantName() { return restaurantName; }
    public void setRestaurantName(String restaurantName) { this.restaurantName = restaurantName; }

    public Integer getRemainingMeals() { return remainingMeals; }
    public void setRemainingMeals(Integer remainingMeals) { this.remainingMeals = remainingMeals; }

    public Integer getMealsUsedToday() { return mealsUsedToday; }
    public void setMealsUsedToday(Integer mealsUsedToday) { this.mealsUsedToday = mealsUsedToday; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}

package com.foodpe.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.validation.constraints.NotNull;

@Data
@AllArgsConstructor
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

    // public ScanResponseDTO(Long orderId, Long subscriptionId, Long restaurantId, String restaurantName,
    //                        Integer remainingMeals, Integer mealsUsedToday, String message) {
    //     this.orderId = orderId;
    //     this.subscriptionId = subscriptionId;
    //     this.restaurantId = restaurantId;
    //     this.restaurantName = restaurantName;
    //     this.remainingMeals = remainingMeals;
    //     this.mealsUsedToday = mealsUsedToday;
    //     this.message = message;
    // }

    // // getters and setters
    // public Long getOrderId() { return orderId; }
    // public Long getSubscriptionId() { return subscriptionId; }
    // public Long getRestaurantId() { return restaurantId; }
    // public String getRestaurantName() { return restaurantName; }
    // public Integer getRemainingMeals() { return remainingMeals; }
    // public Integer getMealsUsedToday() { return mealsUsedToday; }
    // public String getMessage() { return message; }
}

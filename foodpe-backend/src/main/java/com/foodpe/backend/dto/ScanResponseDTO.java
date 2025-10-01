package com.foodpe.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ScanResponseDTO {
    private Long orderId;
    private Long subscriptionId;
    private Long restaurantId;
    private String restaurantName;
    private Integer remainingMeals;
    private Integer mealsUsedToday;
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

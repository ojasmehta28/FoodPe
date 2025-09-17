package com.foodpe.backend.dto;

public class WalletPaymentRequest {
    private Long userId;
    private Long restaurantId;
    private String planType;
    private Double price;
    private String description;  // "Subscription - Monthly"
    private Integer mealsIncluded; // <-- added

    // ✅ Getters & Setters
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public Long getRestaurantId() { return restaurantId; }
    public void setRestaurantId(Long restaurantId) { this.restaurantId = restaurantId; }

    public String getPlanType() { return planType; }
    public void setPlanType(String planType) { this.planType = planType; }

    public Double getPrice() { return price; }
    public void setPrice(Double price) { this.price = price; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Integer getMealsIncluded() { return mealsIncluded; } // <-- getter
    public void setMealsIncluded(Integer mealsIncluded) { this.mealsIncluded = mealsIncluded; } // <-- setter
}

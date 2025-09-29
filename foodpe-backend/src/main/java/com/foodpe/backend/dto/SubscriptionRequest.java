package com.foodpe.backend.dto;

public class SubscriptionRequest {
    private Long userId;
    private Long planId;
    private Integer mealsIncluded; // optional override (else default from plan)

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public Long getPlanId() { return planId; }
    public void setPlanId(Long planId) { this.planId = planId; }

    public Integer getMealsIncluded() { return mealsIncluded; }
    public void setMealsIncluded(Integer mealsIncluded) { this.mealsIncluded = mealsIncluded; }
}
        
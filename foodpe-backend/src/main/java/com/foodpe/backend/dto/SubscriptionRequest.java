package com.foodpe.backend.dto;

import jakarta.validation.constraints.NotNull;
public class SubscriptionRequest {
    @NotNull(message = "userId is required")
    private Long userId;
    @NotNull(message = "planId is required")
    private Long planId;
    @NotNull(message = "mealsIncluded is required")
    private Integer mealsIncluded; // optional override (else default from plan)

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public Long getPlanId() { return planId; }
    public void setPlanId(Long planId) { this.planId = planId; }

    public Integer getMealsIncluded() { return mealsIncluded; }
    public void setMealsIncluded(Integer mealsIncluded) { this.mealsIncluded = mealsIncluded; }
}
        
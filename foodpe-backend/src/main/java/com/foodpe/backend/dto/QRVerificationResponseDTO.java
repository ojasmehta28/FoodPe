package com.foodpe.backend.dto;

import java.time.LocalDateTime;

public class QRVerificationResponseDTO {
    private boolean success;
    private String message;
    private Long orderId;
    private Long subscriptionId;
    private String customerName;
    private String mealType;
    private Integer remainingMeals;
    private LocalDateTime verifiedAt;

    public QRVerificationResponseDTO(boolean success, String message, Long orderId,
                                      Long subscriptionId, String customerName, String mealType,
                                      Integer remainingMeals, LocalDateTime verifiedAt) {
        this.success = success;
        this.message = message;
        this.orderId = orderId;
        this.subscriptionId = subscriptionId;
        this.customerName = customerName;
        this.mealType = mealType;
        this.remainingMeals = remainingMeals;
        this.verifiedAt = verifiedAt;
    }

    // Getters
    public boolean isSuccess() { return success; }
    public String getMessage() { return message; }
    public Long getOrderId() { return orderId; }
    public Long getSubscriptionId() { return subscriptionId; }
    public String getCustomerName() { return customerName; }
    public String getMealType() { return mealType; }
    public Integer getRemainingMeals() { return remainingMeals; }
    public LocalDateTime getVerifiedAt() { return verifiedAt; }
}

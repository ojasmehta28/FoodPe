package com.foodpe.backend.dto;

import java.time.LocalDateTime;

public class QRCodeResponseDTO {
    private Long orderId;
    private Long subscriptionId;
    private Long restaurantId;
    private String restaurantName;
    private String qrCodeData;
    private String verificationCode;
    private String mealType;
    private LocalDateTime expiresAt;
    private String message;

    public QRCodeResponseDTO(Long orderId, Long subscriptionId, Long restaurantId,
                              String restaurantName, String qrCodeData, String verificationCode,
                              String mealType, LocalDateTime expiresAt, String message) {
        this.orderId = orderId;
        this.subscriptionId = subscriptionId;
        this.restaurantId = restaurantId;
        this.restaurantName = restaurantName;
        this.qrCodeData = qrCodeData;
        this.verificationCode = verificationCode;
        this.mealType = mealType;
        this.expiresAt = expiresAt;
        this.message = message;
    }

    // Getters
    public Long getOrderId() { return orderId; }
    public Long getSubscriptionId() { return subscriptionId; }
    public Long getRestaurantId() { return restaurantId; }
    public String getRestaurantName() { return restaurantName; }
    public String getQrCodeData() { return qrCodeData; }
    public String getVerificationCode() { return verificationCode; }
    public String getMealType() { return mealType; }
    public LocalDateTime getExpiresAt() { return expiresAt; }
    public String getMessage() { return message; }
}

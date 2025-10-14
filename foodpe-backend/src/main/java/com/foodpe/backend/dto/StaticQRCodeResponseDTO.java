package com.foodpe.backend.dto;

/**
 * Response DTO for the static QR code content needed by a restaurant.
 * The 'qrContent' is the string that will be encoded into the physical QR image.
 */
public class StaticQRCodeResponseDTO {
    private Long restaurantId;
    private String qrContent; // Example: "FOODPE_R_2"

    public StaticQRCodeResponseDTO(Long restaurantId, String qrContent) {
        this.restaurantId = restaurantId;
        this.qrContent = qrContent;
    }

    // Getters
    public Long getRestaurantId() { return restaurantId; }
    public String getQrContent() { return qrContent; }
}

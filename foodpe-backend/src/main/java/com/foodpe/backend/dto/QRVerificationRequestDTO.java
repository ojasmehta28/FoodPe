package com.foodpe.backend.dto;

import jakarta.validation.constraints.NotNull;

public class QRVerificationRequestDTO {
    @NotNull
    // In the customer-scan flow, the staff often uses a short code or an Order ID
    private Long orderId; 
    
    @NotNull
    private Long ownerId; // Restaurant owner/staff ID

    public Long getOrderId() { return orderId; }
    public void setOrderId(Long orderId) { this.orderId = orderId; }
    
    public Long getOwnerId() { return ownerId; }
    public void setOwnerId(Long ownerId) { this.ownerId = ownerId; }
}

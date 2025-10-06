package com.foodpe.backend.dto;

import jakarta.validation.constraints.NotNull;

public class QRVerificationRequestDTO {
    @NotNull
    private String qrCodeData;
    
    @NotNull
    private Long ownerId; // Restaurant owner ID

    public String getQrCodeData() { return qrCodeData; }
    public void setQrCodeData(String qrCodeData) { this.qrCodeData = qrCodeData; }
    
    public Long getOwnerId() { return ownerId; }
    public void setOwnerId(Long ownerId) { this.ownerId = ownerId; }
}
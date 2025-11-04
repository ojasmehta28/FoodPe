// UpdateFCMTokenRequest.java
package com.foodpe.backend.dto;

import jakarta.validation.constraints.NotNull;

public class UpdateFCMTokenRequest {
    @NotNull
    private Long userId;
    
    @NotNull
    private String fcmToken;
    
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    
    public String getFcmToken() { return fcmToken; }
    public void setFcmToken(String fcmToken) { this.fcmToken = fcmToken; }
}
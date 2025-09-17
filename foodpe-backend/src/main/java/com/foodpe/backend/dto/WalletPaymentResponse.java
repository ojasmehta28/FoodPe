package com.foodpe.backend.dto;

public class WalletPaymentResponse {
    private boolean success;
    private String message;
    private Double remainingBalance;

    // ✅ Getters & Setters
    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public Double getRemainingBalance() { return remainingBalance; }
    public void setRemainingBalance(Double remainingBalance) { this.remainingBalance = remainingBalance; }
}

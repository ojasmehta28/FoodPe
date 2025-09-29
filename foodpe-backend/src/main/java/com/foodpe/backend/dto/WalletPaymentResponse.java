package com.foodpe.backend.dto;

import java.math.BigDecimal;

public class WalletPaymentResponse {
    private boolean success;
    private String message;
    private BigDecimal remainingBalance;

    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public BigDecimal getRemainingBalance() { return remainingBalance; }
    public void setRemainingBalance(BigDecimal remainingBalance) { this.remainingBalance = remainingBalance; }
}

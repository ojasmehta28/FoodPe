package com.foodpe.backend.dto;

import java.math.BigDecimal;
import jakarta.validation.constraints.NotNull;

public class WalletPaymentResponse {
    @NotNull(message = "success is required")
    private boolean success;
    @NotNull(message = "message is required")
    private String message;
    @NotNull(message = "remainingBalance is required")
    private BigDecimal remainingBalance;

    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public BigDecimal getRemainingBalance() { return remainingBalance; }
    public void setRemainingBalance(BigDecimal remainingBalance) { this.remainingBalance = remainingBalance; }
}

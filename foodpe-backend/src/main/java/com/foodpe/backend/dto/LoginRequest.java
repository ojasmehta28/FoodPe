package com.foodpe.backend.dto;

import jakarta.validation.constraints.NotNull;

public class LoginRequest {
    @NotNull(message = "phone is required")
    private String phone;
    @NotNull(message = "password is required") 
    private String password;

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}

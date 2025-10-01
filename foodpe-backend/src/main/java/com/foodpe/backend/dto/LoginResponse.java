package com.foodpe.backend.dto;

import jakarta.validation.constraints.NotNull;

public class LoginResponse {

    private String token;
    @NotNull (message = "userId is required")
    private Long userId;
    @NotNull (message = "phone is required")
    private String phone;
    @NotNull (message = "role is required")
    private String role;

    public LoginResponse(String token, Long userId, String phone, String role) {
        this.token = token;
        this.userId = userId;
        this.phone = phone;
        this.role = role;
    }

    // getters
    public String getToken() { return token; }
    public Long getUserId() { return userId; }
    public String getPhone() { return phone; }
    public String getRole() { return role; }
}

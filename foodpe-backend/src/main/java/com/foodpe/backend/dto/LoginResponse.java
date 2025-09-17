package com.foodpe.backend.dto;

public class LoginResponse {
    private String token;
    private Long userId;
    private String phone;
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

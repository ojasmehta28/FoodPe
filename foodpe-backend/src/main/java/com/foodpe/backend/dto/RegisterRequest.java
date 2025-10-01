package com.foodpe.backend.dto;

import com.foodpe.backend.model.Role;
import jakarta.validation.constraints.NotNull;

public class RegisterRequest {
    @NotNull(message = "phone is required")
    private String phone;
    @NotNull(message = "email is required")
    private String email;
    @NotNull(message = "name is required")
    private String name;
    @NotNull(message = "address is required")
    private String address;
    @NotNull(message = "password is required")
    private String password;
    @NotNull(message = "role is required")
    private Role role;

    // getters + setters
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }
}

package com.foodpe.backend.dto;

import jakarta.validation.constraints.NotNull;

/**
 * DTO for retrieving and displaying a user's profile information.
 * Used as the return type for successful user creation or profile retrieval.
 */
public class UserProfileResponse {

    @NotNull
    private Long id;

    @NotNull
    private String email;

    @NotNull
    private String fullName;
    
    @NotNull
    private String phoneNumber;

    @NotNull
    private String role; // The user's role (e.g., "CUSTOMER", "RIDER", "ADMIN")

    // Default Constructor (required for JSON deserialization)
    public UserProfileResponse() {
    }

    // Constructor to easily map from the User Entity
    public UserProfileResponse(Long id, String email, String fullName, String phoneNumber, String role) {
        this.id = id;
        this.email = email;
        this.fullName = fullName;
        this.phoneNumber = phoneNumber;
        this.role = role;
    }

    // Getters and Setters (POJO Style)
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
}

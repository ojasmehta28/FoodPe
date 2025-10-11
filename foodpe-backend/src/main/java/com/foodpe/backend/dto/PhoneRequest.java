package com.foodpe.backend.dto;

/**
 * Simple DTO to carry a phone number for profile retrieval.
 * WARNING: Using this DTO to identify a user is insecure as it bypasses
 * the Spring Security context (JWT) and allows clients to request data for any phone number.
 */
public class PhoneRequest {
    private String phone;

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }
    
    // Default constructor is necessary for Spring deserialization
    public PhoneRequest() {}
}

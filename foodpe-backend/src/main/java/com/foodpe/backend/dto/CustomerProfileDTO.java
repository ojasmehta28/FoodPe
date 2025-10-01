package com.foodpe.backend.dto;

import jakarta.validation.constraints.NotNull;
import com.foodpe.backend.model.User;

public class CustomerProfileDTO {
    @NotNull(message = "userId is required")
    private Long userId;
    @NotNull(message = "name is required")
    private String name;
    @NotNull(message = "email is required")
    private String email;
    @NotNull(message = "phone is required")
    private String phone;

    public CustomerProfileDTO(User user) {
         this.userId = user.getId();
        this.name = user.getName();
        this.email = user.getEmail();
        this.phone = user.getPhone();
    }

    public Long getUserId() { return userId; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
}

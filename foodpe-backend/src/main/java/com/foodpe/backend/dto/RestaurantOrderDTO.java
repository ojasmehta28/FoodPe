package com.foodpe.backend.dto;

import java.time.LocalDateTime;
import jakarta.validation.constraints.NotNull;

public class RestaurantOrderDTO {
    @NotNull(message = "orderId is required")
    private Long orderId;
    @NotNull(message = "customerName is required")
    private String customerName;
    @NotNull(message = "orderTime is required")
    private LocalDateTime orderTime;
    @NotNull(message = "status is required")
    private String status;

    public RestaurantOrderDTO(Long orderId, String customerName, LocalDateTime orderTime, String status) {
        this.orderId = orderId;
        this.customerName = customerName;
        this.orderTime = orderTime;
        this.status = status;
    }

    // Getters
    public Long getOrderId() { return orderId; }
    public String getCustomerName() { return customerName; }
    public LocalDateTime getOrderTime() { return orderTime; }
    public String getStatus() { return status; }
}

package com.foodpe.backend.dto;

import java.time.LocalDateTime;

public class RestaurantOrderDTO {
    private Long orderId;
    private String customerName;
    private LocalDateTime orderTime;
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

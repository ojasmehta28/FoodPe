package com.foodpe.backend.dto;

import java.math.BigDecimal;
import java.util.List;

public class RestaurantDashboardResponseDTO {
    private Long restaurantId;
    private String restaurantName;
    private Integer totalOrders;
    private Integer successfulOrders;
    private BigDecimal totalEarnings;
    private List<OrderSummary> recentOrders;

    public static class OrderSummary {
        public Long orderId;
        public Long userId;
        public String userName;
        public String status;
        public String createdAt;
        public Double amount;
    }

    // getters/setters
    public Long getRestaurantId() { return restaurantId; }
    public void setRestaurantId(Long restaurantId) { this.restaurantId = restaurantId; }
    public String getRestaurantName() { return restaurantName; }
    public void setRestaurantName(String restaurantName) { this.restaurantName = restaurantName; }
    public Integer getTotalOrders() { return totalOrders; }
    public void setTotalOrders(Integer totalOrders) { this.totalOrders = totalOrders; }
    public Integer getSuccessfulOrders() { return successfulOrders; }
    public void setSuccessfulOrders(Integer successfulOrders) { this.successfulOrders = successfulOrders; }
    public BigDecimal getTotalEarnings() { return totalEarnings; }
    public void setTotalEarnings(BigDecimal totalEarnings) { this.totalEarnings = totalEarnings; }
    public List<OrderSummary> getRecentOrders() { return recentOrders; }
    public void setRecentOrders(List<OrderSummary> recentOrders) { this.recentOrders = recentOrders; }
}

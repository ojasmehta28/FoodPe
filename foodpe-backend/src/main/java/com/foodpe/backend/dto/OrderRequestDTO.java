package com.foodpe.backend.dto;

import java.util.List;
import jakarta.validation.constraints.NotNull;

public class OrderRequestDTO {
    @NotNull(message = "userId is required")
    private Long userId;
    @NotNull(message = "restaurantId is required")
    private Long restaurantId;
    @NotNull(message = "paymentMethod is required")
    private String paymentMethod;
    @NotNull(message ="items is required") 
    private List<OrderItemDTO> items;

    // Inner DTO for items
    public static class OrderItemDTO {
        private Long menuId;
        private int quantity;

        // Getters and Setters
        public Long getMenuId() { return menuId; }
        public void setMenuId(Long menuId) { this.menuId = menuId; }

        public int getQuantity() { return quantity; }
        public void setQuantity(int quantity) { this.quantity = quantity; }
    }

    // Getters and Setters
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public Long getRestaurantId() { return restaurantId; }
    public void setRestaurantId(Long restaurantId) { this.restaurantId = restaurantId; }

    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }

    public List<OrderItemDTO> getItems() { return items; }
    public void setItems(List<OrderItemDTO> items) { this.items = items; }
}

package com.foodpe.backend.dto;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive; // Added
import jakarta.validation.Valid; // Added for nested DTO validation
import com.fasterxml.jackson.annotation.JsonInclude;
import com.foodpe.backend.model.Order;
import com.foodpe.backend.model.OrderItem; // Assuming you have an OrderItem model
import java.math.BigDecimal;

public class OrderResponseDTO {
    @NotNull(message = "orderId is required")
    @Positive(message = "orderId must be positive")
    private Long orderId;
    
    @NotNull(message = "userId is required")
    @Positive(message = "userId must be positive")
    private Long userId;
    
    @NotNull(message = "userName is required")
    private String userName; 
    
    @NotNull(message = "restaurantId is required")
    @Positive(message = "restaurantId must be positive")
    private Long restaurantId;
    
    @NotNull(message = "restaurantName is required")
    private String restaurantName; 
    
    @NotNull(message = "status is required")
    private String status;
    
    @NotNull(message = "totalAmount is required")
    @Positive(message = "totalAmount must be positive")
    private Double totalAmount;
    
    @NotNull(message = "paymentMethod is required")
    private String paymentMethod;
    
    @NotNull(message = "createdAt is required")
    private LocalDateTime createdAt;
    
    @NotNull(message = "paid is required")
    private boolean paid; 
    
    @Valid // Check validation constraints on items inside this list
    private List<OrderItemDTO> items;

    // FIX: Constructor to map Order Entity to DTO (Used by OrderResponseDTO::new)
    public OrderResponseDTO(Order order) {
        this.orderId = order.getId();
        
        // Added null checks for User
        this.userId = order.getUser() != null ? order.getUser().getId() : null;
        this.userName = order.getUser() != null ? order.getUser().getName() : "N/A";
        
        // Assuming Restaurant is always present
        this.restaurantId = order.getRestaurant().getId(); 
        this.restaurantName = order.getRestaurant().getName(); 
        this.createdAt = order.getCreatedAt();
        
        // Assuming OrderStatus is an enum
        this.status = order.getStatus() != null ? order.getStatus().name() : "UNKNOWN"; 
        
        this.paid = order.isPaid();
        
        // FIX: getPaymentMethod() returns String, so .name() is removed.
        this.paymentMethod = order.getPaymentMethod(); 
        
        // Added null check for total amount (which is BigDecimal in model)
        this.totalAmount = order.getTotalAmount() != null ? order.getTotalAmount().doubleValue() : 0.0;
        
        this.items = order.getItems().stream()
                        .map(OrderItemDTO::new)
                        .collect(Collectors.toList());
    }
    
    // ✅ Constructor for easier mapping (kept for completeness)
    public OrderResponseDTO(Long orderId,
                            Long userId,
                            String userName,
                            Long restaurantId,
                            String restaurantName,
                            LocalDateTime createdAt,
                            String status,
                            boolean paid,
                            String paymentMethod,
                            Double totalAmount,
                            List<OrderItemDTO> items) {
        this.orderId = orderId;
        this.userId = userId;
        this.userName = userName;
        this.restaurantId = restaurantId;
        this.restaurantName = restaurantName;
        this.createdAt = createdAt;
        this.status = status;
        this.paid = paid;
        this.paymentMethod = paymentMethod;
        this.totalAmount = totalAmount;
        this.items = items;
    }
    
    // ✅ Default constructor (needed by Jackson)
    public OrderResponseDTO() {}

    // Getters and Setters
    public Long getOrderId() { return orderId; }
    public void setOrderId(Long orderId) { this.orderId = orderId; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }

    public Long getRestaurantId() { return restaurantId; }
    public void setRestaurantId(Long restaurantId) { this.restaurantId = restaurantId; }

    public String getRestaurantName() { return restaurantName; }
    public void setRestaurantName(String restaurantName) { this.restaurantName = restaurantName; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(Double totalAmount) { this.totalAmount = totalAmount; }

    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public boolean isPaid() { return paid; }
    public void setPaid(boolean paid) { this.paid = paid; }

    public List<OrderItemDTO> getItems() { return items; }
    public void setItems(List<OrderItemDTO> items) { this.items = items; }

    // Inner DTO for items
    public static class OrderItemDTO {
        @NotNull(message = "menuId is required")
        @Positive(message = "menuId must be positive") // Added
        private Long menuId;
        
        @NotNull(message = "itemName is required")
        private String itemName;
        
        @NotNull(message = "quantity is required")
        @Positive(message = "quantity must be positive") // Added
        private int quantity;
        
        @NotNull(message = "price is required")
        @Positive(message = "price must be positive") // Added
        private Double price;

        // Constructor to map OrderItem Entity to DTO
        public OrderItemDTO(OrderItem orderItem) {
            this.menuId = orderItem.getMenu().getId(); // Assuming OrderItem links to Menu
            this.itemName = orderItem.getMenu().getName(); // Assuming Menu has name
            this.quantity = orderItem.getQuantity();
            
            // Assuming getPrice() on OrderItem returns BigDecimal and converting safely to Double
            this.price = orderItem.getPrice() != null ? orderItem.getPrice().doubleValue() : 0.0;
        }

        public OrderItemDTO() {} // Default constructor

        public Long getMenuId() { return menuId; }
        public void setMenuId(Long menuId) { this.menuId = menuId; }

        public String getItemName() { return itemName; }
        public void setItemName(String itemName) { this.itemName = itemName; }

        public int getQuantity() { return quantity; }
        public void setQuantity(int quantity) { this.quantity = quantity; }

        public Double getPrice() { return price; }
        public void setPrice(Double price) { this.price = price; }
    }
}

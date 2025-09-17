package com.foodpe.backend.dto;

import java.math.BigDecimal;

public class MenuResponseDTO {
    private Long id;
    private String itemName;
    private String description;
    private BigDecimal price;
    private Long restaurantId;

    public MenuResponseDTO(Long id, String itemName, String description, BigDecimal price, Long restaurantId) {
        this.id = id;
        this.itemName = itemName;
        this.description = description;
        this.price = price;
        this.restaurantId = restaurantId;
    }

    // Getters
    public Long getId() {
        return id;
    }
    public String getItemName() {
        return itemName;
    }
    public String getDescription() {
        return description;
    }
    public BigDecimal getPrice() {
        return price;
    }
    public Long getRestaurantId() {
        return restaurantId;
    }
}

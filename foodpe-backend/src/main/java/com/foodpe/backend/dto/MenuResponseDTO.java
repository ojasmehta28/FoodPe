package com.foodpe.backend.dto;

import java.math.BigDecimal;
import jakarta.validation.constraints.NotNull;

public class MenuResponseDTO {
    @NotNull(message = "id is required")
    private Long id;
    @NotNull(message = "itemName is required")
    private String itemName;
    @NotNull(message = "description is required")
    private String description;
    @NotNull(message = "price is required")
    private BigDecimal price;
    @NotNull(message = "restaurantId is required")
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

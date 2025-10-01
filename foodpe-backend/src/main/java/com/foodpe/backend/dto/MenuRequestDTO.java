package com.foodpe.backend.dto;

import java.math.BigDecimal;
import jakarta.validation.constraints.NotNull;

public class MenuRequestDTO {
    @NotNull(message = "itemName is required")
    private String itemName;
    @NotNull(message = "description is required")
    private String description;
    @NotNull(message = "price is required")
    private BigDecimal price;

    // Getters & Setters
    public String getItemName() {
        return itemName;
    }
    public void setItemName(String itemName) {
        this.itemName = itemName;
    }

    public String getDescription() {
        return description;
    }
    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getPrice() {
        return price;
    }
    public void setPrice(BigDecimal price) {
        this.price = price;
    }
}

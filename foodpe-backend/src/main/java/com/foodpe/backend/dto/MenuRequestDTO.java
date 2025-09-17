package com.foodpe.backend.dto;

import java.math.BigDecimal;

public class MenuRequestDTO {
    private String itemName;
    private String description;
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

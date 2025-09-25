package com.foodpe.backend.dto;

import java.math.BigDecimal;

public class PlanRequestDTO {

    private String name;
    private BigDecimal price;
    private Integer durationInDays;

    // Default constructor
    public PlanRequestDTO() {}

    // Parameterized constructor
    public PlanRequestDTO(String name, BigDecimal price, Integer durationInDays) {
        this.name = name;
        this.price = price;
        this.durationInDays = durationInDays;
    }

    // Getters and Setters
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public Integer getDurationInDays() {
        return durationInDays;
    }

    public void setDurationInDays(Integer durationInDays) {
        this.durationInDays = durationInDays;
    }

    @Override
    public String toString() {
        return "PlanRequestDTO{" +
                "name='" + name + '\'' +
                ", price=" + price +
                ", durationInDays=" + durationInDays +
                '}';
    }
}


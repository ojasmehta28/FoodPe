package com.foodpe.backend.dto;

import java.math.BigDecimal;
import jakarta.validation.constraints.NotNull;
public class PlanRequestDTO {

    @NotNull(message = "name is required")
    private String name;
    @NotNull(message = "price is required")
    private BigDecimal price;
    @NotNull(message = "durationInDays is required")
    private Integer durationInDays;
    @NotNull(message = "mealCount is required")
    private Integer mealCount;

    // Default constructor
    public PlanRequestDTO() {}

    // Parameterized constructor
    public PlanRequestDTO(String name, BigDecimal price, Integer durationInDays, Integer mealCount) {
        this.name = name;
        this.price = price;
        this.durationInDays = durationInDays;
        this.mealCount = mealCount;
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

    public Integer getMealCount() {
        return mealCount;
    }

    public void setMealCount(Integer mealCount){
        this.mealCount = mealCount;
    }

    @Override
    public String toString() {
        return "PlanRequestDTO{" +
                "name='" + name + '\'' +
                ", price=" + price +
                ", durationInDays=" + durationInDays +
                ", mealCount=" + mealCount +
                '}';
    }
}


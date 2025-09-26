package com.foodpe.backend.dto;


import com.foodpe.backend.model.Plan;
import java.math.BigDecimal;

public class PlanResponseDTO {

    private Long id;
    private String name;
    private BigDecimal price;
    private Integer durationInDays;
    private Boolean isActive;
    private Integer mealCount;

    // Default constructor
    public PlanResponseDTO() {}

    // Constructor from Plan entity
    public PlanResponseDTO(Plan plan) {
        this.id = plan.getId();
        this.name = plan.getName();
        this.price = plan.getPrice();
        this.durationInDays = plan.getDurationInDays();
        this.isActive = plan.getIsActive();
        this.mealCount = plan.getMealCount();
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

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

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    public Integer getMealCount() {
        return mealCount;
    }

    public void setMealCount(Integer mealCount) {
        this.mealCount = mealCount;
    }

    @Override
    public String toString() {
        return "PlanResponseDTO{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", price=" + price +
                ", durationInDays=" + durationInDays +
                ", isActive=" + isActive +
                ", mealCount=" + mealCount +
                '}';
    }
}


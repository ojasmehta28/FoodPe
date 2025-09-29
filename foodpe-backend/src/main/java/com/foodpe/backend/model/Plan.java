package com.foodpe.backend.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "plans")
public class Plan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "plan_id") 
    private Long id;

    @Column(nullable = false, unique = true)
    private String name; // e.g., "Weekly", "Monthly", "Quarterly"

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal price;

    @Column(nullable = false)
    private Integer durationInDays; // e.g., 7, 30, 90

    @Column(nullable = false)
    private Integer mealCount; // e.g., 5, 20, 60

    @Column(nullable = false)
    private Boolean isActive = true;

    // Default no-args constructor required by JPA/Hibernate
    public Plan() {} 

    // Main constructor - requires 4 arguments: name, price, duration, mealCount
    public Plan(String name, BigDecimal price, Integer durationInDays, Integer mealCount) {
        this.name = name;
        this.price = price;
        this.durationInDays = durationInDays;
        this.mealCount = mealCount;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }

    public Integer getDurationInDays() { return durationInDays; }
    public void setDurationInDays(Integer durationInDays) { this.durationInDays = durationInDays; }

    public Integer getMealCount() { return mealCount; }
    public void setMealCount(Integer mealCount) { this.mealCount = mealCount; }

    public Boolean getIsActive() { return isActive; }
    public void setIsActive(Boolean isActive) { this.isActive = isActive; }
}
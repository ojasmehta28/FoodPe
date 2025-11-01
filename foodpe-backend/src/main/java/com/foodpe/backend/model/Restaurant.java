package com.foodpe.backend.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * Represents a Restaurant entity managed by the FoodPe application.
 * Stores core information, ownership, location, and operational data like capacity.
 */
@Entity
@Table(name = "restaurants")
public class Restaurant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // The owner/manager of the restaurant (a User entity)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id", nullable = false) 
    private User owner;

    @NotBlank
    @Column(nullable = false)
    private String name; // Restaurant name

    @NotBlank
    @Column(nullable = false)
    private String type; // "Veg" or "Veg/Non-Veg"

    @NotBlank
    @Column(nullable = false)
    private String address;

    @NotBlank
    @Column(nullable = false)
    private String city;

    private double rating = 0.0; // Default rating 0.0

    private boolean verified = false;

    // --- LOCATION FIELDS ---
    @Column(name = "latitude")
    private Double latitude;

    @Column(name = "longitude")
    private Double longitude;

    // --- CAPACITY FIELDS ---
    // This field is required to resolve the original getMaxCapacity() error.
    @Column(name = "max_capacity")
    private Integer maxCapacity = 50; // Default capacity

    @Column(name = "current_occupancy")
    private Integer currentOccupancy = 0; // Current number of customers

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    /**
     * Default no-argument constructor required by JPA.
     */
    public Restaurant() {}

    /**
     * Constructor for creating a new Restaurant with basic required details.
     */
    public Restaurant(String name, String type, String address, String city) {
        this.name = name;
        this.type = type;
        this.address = address;
        this.city = city;
    }

    // --- CORE GETTERS & SETTERS ---

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public User getOwner() { return owner; }
    public void setOwner(User owner) { this.owner = owner; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public double getRating() { return rating; }
    public void setRating(double rating) { this.rating = rating; }

    public boolean isVerified() { return verified; }
    public void setVerified(boolean verified) { this.verified = verified; }

    // --- LOCATION GETTERS & SETTERS ---

    public Double getLatitude() { return latitude; }
    public void setLatitude(Double latitude) { this.latitude = latitude; }

    public Double getLongitude() { return longitude; }
    public void setLongitude(Double longitude) { this.longitude = longitude; }

    // --- CAPACITY GETTERS & SETTERS ---

    public Integer getMaxCapacity() { return maxCapacity; }
    public void setMaxCapacity(Integer maxCapacity) { this.maxCapacity = maxCapacity; }

    public Integer getCurrentOccupancy() { return currentOccupancy; }
    public void setCurrentOccupancy(Integer currentOccupancy) { this.currentOccupancy = currentOccupancy; }

    // --- TIMESTAMP GETTER & SETTER ---

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}

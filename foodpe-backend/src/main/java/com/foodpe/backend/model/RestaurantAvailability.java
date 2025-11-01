package com.foodpe.backend.model;

import jakarta.persistence.*;
import java.time.LocalDate;

/**
 * Entity to track the specific capacity and occupancy for a Restaurant on a given day.
 * This is separate from the Restaurant's maximum capacity defined in the Restaurant model,
 * allowing daily capacity management (e.g., closing for a day or reducing capacity).
 *
 * It uses a unique constraint on (restaurant_id, date) to ensure only one capacity
 * record exists per restaurant per day.
 */
@Entity
@Table(name = "restaurant_availability", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"restaurant_id", "date"})
})
public class RestaurantAvailability {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "restaurant_id", nullable = false)
    private Restaurant restaurant;

    @Column(nullable = false)
    private LocalDate date;

    // The maximum number of tables/bookings/people the restaurant accepts on this specific date.
    @Column(nullable = false)
    private Integer dailyCapacity;

    // The number of tables/bookings/people currently reserved or occupied for this date.
    @Column(nullable = false)
    private Integer currentBookings = 0;

    // --- Constructors ---

    public RestaurantAvailability() {}

    public RestaurantAvailability(Restaurant restaurant, LocalDate date, Integer dailyCapacity) {
        this.restaurant = restaurant;
        this.date = date;
        this.dailyCapacity = dailyCapacity;
    }

    // --- Getters and Setters ---

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Restaurant getRestaurant() {
        return restaurant;
    }

    public void setRestaurant(Restaurant restaurant) {
        this.restaurant = restaurant;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public Integer getDailyCapacity() {
        return dailyCapacity;
    }

    public void setDailyCapacity(Integer dailyCapacity) {
        this.dailyCapacity = dailyCapacity;
    }

    public Integer getCurrentBookings() {
        return currentBookings;
    }

    public void setCurrentBookings(Integer currentBookings) {
        this.currentBookings = currentBookings;
    }
}

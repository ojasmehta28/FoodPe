package com.foodpe.backend.repository;

import com.foodpe.backend.model.RestaurantAvailability;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Optional;

/**
 * Repository for accessing and managing daily capacity and occupancy data
 * for restaurants using the RestaurantAvailability entity.
 */
@Repository
public interface RestaurantAvailabilityRepository extends JpaRepository<RestaurantAvailability, Long> {

    /**
     * Finds a specific availability record for a given restaurant and date.
     * This is crucial for checking if a capacity entry already exists before creating a new one.
     *
     * @param restaurantId The ID of the restaurant.
     * @param date The specific date for availability.
     * @return An Optional containing the RestaurantAvailability record, if found.
     */
    Optional<RestaurantAvailability> findByRestaurantIdAndDate(Long restaurantId, LocalDate date);
}

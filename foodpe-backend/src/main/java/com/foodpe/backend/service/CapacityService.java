package com.foodpe.backend.service;

import com.foodpe.backend.model.Restaurant;
import com.foodpe.backend.model.RestaurantAvailability;
import com.foodpe.backend.repository.RestaurantAvailabilityRepository;
import com.foodpe.backend.repository.RestaurantRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.NoSuchElementException;
import java.util.Optional;

/**
 * Service class for managing restaurant daily availability and capacity.
 * This service handles setting daily capacity, checking availability, and reserving slots.
 */
@Service
public class CapacityService {

    private final RestaurantAvailabilityRepository availabilityRepository;
    private final RestaurantRepository restaurantRepository;

    @Autowired
    public CapacityService(
            RestaurantAvailabilityRepository availabilityRepository,
            RestaurantRepository restaurantRepository) {
        this.availabilityRepository = availabilityRepository;
        this.restaurantRepository = restaurantRepository;
    }

    /**
     * Retrieves the availability record for a given restaurant and date.
     * If no specific record exists, it defaults to the maximum occupancy defined in the Restaurant model.
     *
     * @param restaurantId The ID of the restaurant.
     * @param date The date to check availability for.
     * @return The RestaurantAvailability record, or a default one if not explicitly set.
     */
    public RestaurantAvailability getAvailabilityForDate(Long restaurantId, LocalDate date) {
        // 1. Check for a specific daily record
        Optional<RestaurantAvailability> existingAvailability = availabilityRepository.findByRestaurantIdAndDate(restaurantId, date);

        if (existingAvailability.isPresent()) {
            return existingAvailability.get();
        }

        // 2. If no specific daily record, load the Restaurant and use its default max capacity
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new NoSuchElementException("Restaurant not found with ID: " + restaurantId));

        // Create a transient (non-persisted) default object based on the Restaurant's maximum occupancy
        // Note: The Restaurant model uses 'maxCapacity', so we map to that field.
        RestaurantAvailability defaultAvailability = new RestaurantAvailability();
        defaultAvailability.setRestaurant(restaurant);
        defaultAvailability.setDate(date);
        defaultAvailability.setDailyCapacity(restaurant.getMaxCapacity() != null ? restaurant.getMaxCapacity() : Integer.MAX_VALUE);
        defaultAvailability.setCurrentBookings(0); // Assume zero bookings if no record exists
        return defaultAvailability;
    }

    /**
     * Sets or updates the specific daily capacity for a restaurant.
     *
     * @param restaurantId The ID of the restaurant.
     * @param date The date for which to set capacity.
     * @param newCapacity The new maximum capacity for the day.
     * @return The updated or newly created RestaurantAvailability record.
     */
    @Transactional
    public RestaurantAvailability setDailyCapacity(Long restaurantId, LocalDate date, Integer newCapacity) {
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new NoSuchElementException("Restaurant not found with ID: " + restaurantId));

        // Find existing record or create a new one
        RestaurantAvailability availability = availabilityRepository.findByRestaurantIdAndDate(restaurantId, date)
                .orElseGet(() -> new RestaurantAvailability(restaurant, date, 0)); // Start with 0 capacity

        // Validation: New capacity must be greater than or equal to current bookings
        if (newCapacity < availability.getCurrentBookings()) {
            throw new IllegalArgumentException(
                    "Cannot set capacity to " + newCapacity + " as there are already " +
                            availability.getCurrentBookings() + " bookings for this date."
            );
        }

        availability.setDailyCapacity(newCapacity);
        return availabilityRepository.save(availability);
    }

    /**
     * Attempts to reserve a specified number of slots for a restaurant on a given date.
     * This method is called when a user successfully books a meal or table.
     *
     * @param restaurantId The ID of the restaurant.
     * @param date The date to reserve slots for.
     * @param slotsToReserve The number of slots (e.g., 1 for one booking) to reserve.
     * @return The updated RestaurantAvailability record.
     * @throws IllegalStateException if the restaurant is fully booked.
     */
    @Transactional
    public RestaurantAvailability reserveSlots(Long restaurantId, LocalDate date, int slotsToReserve) {
        // Try to find an existing record first
        Optional<RestaurantAvailability> existingAvailability = availabilityRepository.findByRestaurantIdAndDate(restaurantId, date);
        RestaurantAvailability availability;

        if (existingAvailability.isPresent()) {
            availability = existingAvailability.get();
        } else {
            // If no explicit record exists, create one using default maximum capacity from Restaurant entity
            Restaurant restaurant = restaurantRepository.findById(restaurantId)
                    .orElseThrow(() -> new NoSuchElementException("Restaurant not found with ID: " + restaurantId));

            Integer defaultCapacity = restaurant.getMaxCapacity() != null ? restaurant.getMaxCapacity() : Integer.MAX_VALUE;

            availability = new RestaurantAvailability(restaurant, date, defaultCapacity);

            // Persist the default capacity record immediately so subsequent checks see it
            availabilityRepository.save(availability);
        }

        int newBookings = availability.getCurrentBookings() + slotsToReserve;

        if (newBookings > availability.getDailyCapacity()) {
            throw new IllegalStateException(
                    "Restaurant is fully booked for " + date + ". Capacity: " + availability.getDailyCapacity() +
                            ", Current: " + availability.getCurrentBookings()
            );
        }

        availability.setCurrentBookings(newBookings);
        return availabilityRepository.save(availability);
    }

    /**
     * Releases (decrements) a specified number of slots, typically used when an order is cancelled.
     *
     * @param restaurantId The ID of the restaurant.
     * @param date The date to release slots for.
     * @param slotsToRelease The number of slots to release.
     * @return The updated RestaurantAvailability record.
     * @throws IllegalStateException if current bookings would drop below zero.
     */
    @Transactional
    public RestaurantAvailability releaseSlots(Long restaurantId, LocalDate date, int slotsToRelease) {
        RestaurantAvailability availability = availabilityRepository.findByRestaurantIdAndDate(restaurantId, date)
                .orElseThrow(() -> new NoSuchElementException("No availability record found for restaurant ID: " + restaurantId + " on date: " + date));

        int newBookings = availability.getCurrentBookings() - slotsToRelease;

        if (newBookings < 0) {
            // This safety check prevents negative booking counts
            throw new IllegalStateException("Current bookings cannot be negative. Attempted to release " + slotsToRelease + " slots from " + availability.getCurrentBookings() + ".");
        }

        availability.setCurrentBookings(newBookings);
        return availabilityRepository.save(availability);
    }
}

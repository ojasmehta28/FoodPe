package com.foodpe.backend.controller;

import com.foodpe.backend.dto.SetCapacityRequest;
import com.foodpe.backend.model.RestaurantAvailability;
import com.foodpe.backend.service.CapacityService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.NoSuchElementException;

/**
 * REST Controller for managing the specific daily availability and capacity
 * of restaurants, utilizing the CapacityService.
 *
 * Endpoints are restricted to restaurant owners/admins.
 */
@RestController
@RequestMapping("/api/capacity")
public class CapacityController {

    private final CapacityService capacityService;

    @Autowired
    public CapacityController(CapacityService capacityService) {
        this.capacityService = capacityService;
    }

    /**
     * GET endpoint to check the current availability (capacity and current bookings)
     * for a restaurant on a specific date. If no specific capacity is set, it defaults
     * to the restaurant's general max capacity.
     *
     * @param restaurantId The ID of the restaurant.
     * @param date The date to check (format YYYY-MM-DD).
     * @return The RestaurantAvailability record.
     */
    @GetMapping("/{restaurantId}")
    public ResponseEntity<RestaurantAvailability> getAvailability(
            @PathVariable Long restaurantId,
            @RequestParam("date") String date) {
        try {
            LocalDate localDate = LocalDate.parse(date);
            RestaurantAvailability availability = capacityService.getAvailabilityForDate(restaurantId, localDate);
            return ResponseEntity.ok(availability);
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        } catch (Exception e) {
            // Handle parsing errors or other unexpected issues
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    /**
     * PUT endpoint for a restaurant owner to set or update the daily maximum capacity
     * for a specific date.
     *
     * @param restaurantId The ID of the restaurant.
     * @param request DTO containing the date and new capacity.
     * @return The updated RestaurantAvailability record.
     */
    @PutMapping("/{restaurantId}")
    public ResponseEntity<RestaurantAvailability> setDailyCapacity(
            @PathVariable Long restaurantId,
            @Valid @RequestBody SetCapacityRequest request) {
        try {
            RestaurantAvailability updatedAvailability = capacityService.setDailyCapacity(
                    restaurantId,
                    request.getDate(),
                    request.getNewCapacity()
            );
            return ResponseEntity.ok(updatedAvailability);
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        } catch (IllegalArgumentException e) {
            // Thrown if the new capacity is less than current bookings
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }
}

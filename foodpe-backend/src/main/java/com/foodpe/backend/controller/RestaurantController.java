package com.foodpe.backend.controller;

import com.foodpe.backend.model.Restaurant;
import com.foodpe.backend.dto.RestaurantOrderDTO; // Import the DTO used by the service
import com.foodpe.backend.service.RestaurantService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Handles all REST API requests for Restaurant management and discovery.
 * All business logic is delegated to the RestaurantService.
 */
@RestController
@RequestMapping("/api/restaurants")
public class RestaurantController {

    private final RestaurantService restaurantService;

    @Autowired
    public RestaurantController(RestaurantService restaurantService) {
        this.restaurantService = restaurantService;
    }

    // DTO for create: client cannot send id
    public static class CreateRestaurantRequest {
        public String name;
        public String type;
        public String address;
        public String city;
        public Double rating;
        public Long ownerId; // Owner is required for the service layer
        public Double latitude; // New field
        public Double longitude; // New field
    }

    // --- Endpoints delegated to Service ---

    // ✅ Create new restaurant
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseEntity<Restaurant> addRestaurant(@RequestBody CreateRestaurantRequest req) {
        Restaurant saved = restaurantService.createRestaurant(req, req.ownerId);
        return ResponseEntity.ok(saved);
    }
    
    // ✅ Get all restaurants
    @GetMapping("/all")
    public List<Restaurant> getAllRestaurants() {
        return restaurantService.getAllRestaurants();
    }

    // ✅ Get restaurants by city
    @GetMapping("/city/{city}")
    public List<Restaurant> getByCity(@PathVariable String city) {
        return restaurantService.getRestaurantsByCity(city);
    }

    // ✅ Get only verified restaurants
    @GetMapping("/verified")
    public List<Restaurant> getVerifiedRestaurants() {
        return restaurantService.getVerifiedRestaurants();
    }

    // ✅ Verify/unverify restaurant (admin action)
    @PutMapping("/{id}/verify")
    public ResponseEntity<Restaurant> verifyRestaurant(@PathVariable Long id, @RequestParam boolean verified) {
        Restaurant updated = restaurantService.verifyRestaurant(id, verified);
        return ResponseEntity.ok(updated);
    }

    /**
     * FIX: Changed return type to List<RestaurantOrderDTO> to resolve the type mismatch.
     * The service returns the DTO, so the controller must match it.
     */
    @GetMapping("/{id}/orders")
    public List<RestaurantOrderDTO> getRestaurantOrders(@PathVariable Long id) {
        return restaurantService.getRestaurantOrders(id);
    }
    
    // --- NEW Vacancy and Location Endpoints ---
    
    // ✅ Check current vacancy status
    @GetMapping("/{id}/is-vacant")
    public boolean isVacant(@PathVariable Long id) {
        return restaurantService.isVacant(id);
    }

    // ✅ Update occupancy (e.g., +1 when customer enters, -1 when leaves)
    @PutMapping("/{id}/occupancy")
    public ResponseEntity<Restaurant> updateOccupancy(@PathVariable Long id, @RequestParam int delta) {
        try {
            Restaurant updated = restaurantService.updateOccupancy(id, delta);
            return ResponseEntity.ok(updated);
        } catch (IllegalStateException e) {
            // Return 400 Bad Request if occupancy update fails (e.g., over capacity)
            return ResponseEntity.badRequest().body(null);
        }
    }
    
    /**
     * NEW: Find nearby verified restaurants based on user's current location.
     * GET /api/restaurants/nearby?lat=18.5204&lon=73.8567&radiusKm=5
     */
    @GetMapping("/nearby")
    public List<Restaurant> findNearby(
            @RequestParam Double lat,
            @RequestParam Double lon,
            @RequestParam(defaultValue = "5") double radiusKm) {
        
        return restaurantService.findNearbyRestaurants(lat, lon, radiusKm);
    }
}

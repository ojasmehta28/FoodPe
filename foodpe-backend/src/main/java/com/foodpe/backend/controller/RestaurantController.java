package com.foodpe.backend.controller;

import com.foodpe.backend.model.Restaurant;
import com.foodpe.backend.dto.RestaurantOrderDTO;
import com.foodpe.backend.dto.RestaurantResponseDTO;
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

    // 🎯 FIX: Changed return type to RestaurantResponseDTO
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseEntity<RestaurantResponseDTO> addRestaurant(@RequestBody CreateRestaurantRequest req) {
        RestaurantResponseDTO saved = restaurantService.createRestaurant(req, req.ownerId);
        return ResponseEntity.ok(saved);
    }
    
    // Returns List<RestaurantResponseDTO> (already fixed)
    @GetMapping("/all")
    public List<RestaurantResponseDTO> getAllRestaurants() {
        return restaurantService.getAllRestaurants();
    }

    // Returns List<RestaurantResponseDTO> (already fixed)
    @GetMapping("/city/{city}")
    public List<RestaurantResponseDTO> getByCity(@PathVariable String city) {
        return restaurantService.getRestaurantsByCity(city);
    }

    // Returns List<RestaurantResponseDTO> (already fixed)
    @GetMapping("/verified")
    public List<RestaurantResponseDTO> getVerifiedRestaurants() {
        return restaurantService.getVerifiedRestaurants();
    }
    
    /**
     * Updated search endpoint to optionally take location and radius.
     * If latitude and longitude are provided, it performs a combined text and location search.
     * Otherwise, it performs a simple text search.
     */
    @GetMapping("/search")
    public List<RestaurantResponseDTO> searchRestaurants(
        @RequestParam(required = false) String query,
        @RequestParam(required = false) Double lat,
        @RequestParam(required = false) Double lon,
        @RequestParam(defaultValue = "5.0") double radiusKm // Default radius is 5.0 km
    ) {
        if (lat != null && lon != null) {
            // New service method assumed to utilize the geo-query in the repository
            return restaurantService.searchByTextAndLocation(query, lat, lon, radiusKm);
        }
        
        // Fallback to simple text search if location is missing
        return restaurantService.searchRestaurants(query);
    }


    // 🎯 FIX: Changed return type to RestaurantResponseDTO
    @PutMapping("/{id}/verify")
    public ResponseEntity<RestaurantResponseDTO> verifyRestaurant(@PathVariable Long id, @RequestParam boolean verified) {
        RestaurantResponseDTO updated = restaurantService.verifyRestaurant(id, verified);
        return ResponseEntity.ok(updated);
    }

    /**
     * Correct return type for OrderDTOs.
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

    // 🎯 FIX: Changed return type to RestaurantResponseDTO
    @PutMapping("/{id}/occupancy")
    public ResponseEntity<RestaurantResponseDTO> updateOccupancy(@PathVariable Long id, @RequestParam int delta) {
        try {
            RestaurantResponseDTO updated = restaurantService.updateOccupancy(id, delta);
            return ResponseEntity.ok(updated);
        } catch (IllegalStateException e) {
            // Return 400 Bad Request if occupancy update fails (e.g., over capacity)
            return ResponseEntity.badRequest().body(null);
        }
    }
    
    // Returns List<RestaurantResponseDTO> (already fixed)
    @GetMapping("/nearby")
    public List<RestaurantResponseDTO> findNearby(
            @RequestParam Double lat,
            @RequestParam Double lon,
            @RequestParam(defaultValue = "5.0") double radiusKm) {
        
        return restaurantService.findNearbyRestaurants(lat, lon, radiusKm);
    }
}

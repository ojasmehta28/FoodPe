package com.foodpe.backend.controller;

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
 *
 * NOTE: Capacity/Occupancy endpoints are now handled by the CapacityController.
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

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseEntity<RestaurantResponseDTO> addRestaurant(@RequestBody CreateRestaurantRequest req) {
        RestaurantResponseDTO saved = restaurantService.createRestaurant(req, req.ownerId);
        return ResponseEntity.ok(saved);
    }
    
    @GetMapping("/all")
    public List<RestaurantResponseDTO> getAllRestaurants() {
        return restaurantService.getAllRestaurants();
    }

    @GetMapping("/city/{city}")
    public List<RestaurantResponseDTO> getByCity(@PathVariable String city) {
        return restaurantService.getRestaurantsByCity(city);
    }

    @GetMapping("/verified")
    public List<RestaurantResponseDTO> getVerifiedRestaurants() {
        return restaurantService.getVerifiedRestaurants();
    }
    
    /**
     * Search endpoint handles both text search and location-based filtering.
     */
    @GetMapping("/search")
    public List<RestaurantResponseDTO> searchRestaurants(
        @RequestParam(required = false) String query,
        @RequestParam(required = false) Double lat,
        @RequestParam(required = false) Double lon,
        @RequestParam(defaultValue = "5.0") double radiusKm // Default radius is 5.0 km
    ) {
        if (lat != null && lon != null) {
            return restaurantService.searchByTextAndLocation(query, lat, lon, radiusKm);
        }
        
        // Fallback to simple text search if location is missing
        return restaurantService.searchRestaurants(query);
    }

    @PutMapping("/{id}/verify")
    public ResponseEntity<RestaurantResponseDTO> verifyRestaurant(@PathVariable Long id, @RequestParam boolean verified) {
        RestaurantResponseDTO updated = restaurantService.verifyRestaurant(id, verified);
        return ResponseEntity.ok(updated);
    }

    /**
     * Gets orders related to a restaurant.
     */
    @GetMapping("/{id}/orders")
    public List<RestaurantOrderDTO> getRestaurantOrders(@PathVariable Long id) {
        return restaurantService.getRestaurantOrders(id);
    }
    
    // --- Legacy /is-vacant, /occupancy, and /nearby Endpoints REMOVED ---
}

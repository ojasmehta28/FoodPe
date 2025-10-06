package com.foodpe.backend.service;

import com.foodpe.backend.controller.RestaurantController.CreateRestaurantRequest;
import com.foodpe.backend.dto.RestaurantOrderDTO;
import com.foodpe.backend.exception.ResourceNotFoundException;
import com.foodpe.backend.model.Restaurant;
import com.foodpe.backend.model.User;
import com.foodpe.backend.repository.OrderRepository;
import com.foodpe.backend.repository.RestaurantRepository;
import com.foodpe.backend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Handles all business logic related to Restaurants, including creation,
 * verification, location-based discovery, and capacity/vacancy management.
 */
@Service
public class RestaurantService {

    private final RestaurantRepository restaurantRepository;
    private final OrderRepository orderRepository;
    private final UserRepository userRepository;

    @Autowired
    public RestaurantService(RestaurantRepository restaurantRepository,
                             OrderRepository orderRepository,
                             UserRepository userRepository) {
        this.restaurantRepository = restaurantRepository;
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
    }

    // --- Core CRUD Operations ---

    public Restaurant createRestaurant(CreateRestaurantRequest req, Long ownerId) {
        // Assuming we have a ResourceNotFoundException class for clean error handling
        User owner = userRepository.findById(ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("Owner not found with ID: " + ownerId));

        Restaurant r = new Restaurant();
        r.setOwner(owner);
        r.setName(req.name);
        r.setType(req.type);
        r.setAddress(req.address);
        r.setCity(req.city);
        r.setLatitude(req.latitude);
        r.setLongitude(req.longitude);
        r.setRating(req.rating != null ? req.rating : 0.0);
        r.setVerified(false);
        return restaurantRepository.save(r);
    }
    
    public Restaurant getRestaurantById(Long id) {
        return restaurantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found with ID: " + id));
    }

    public List<Restaurant> getAllRestaurants() {
        return restaurantRepository.findAll();
    }
    
    public List<Restaurant> getVerifiedRestaurants() {
        return restaurantRepository.findAll().stream()
                .filter(Restaurant::isVerified)
                .collect(Collectors.toList());
    }

    public List<Restaurant> getRestaurantsByCity(String city) {
        return restaurantRepository.findByCityIgnoreCase(city);
    }
    
    @Transactional
    public Restaurant verifyRestaurant(Long id, boolean verified) {
        Restaurant r = getRestaurantById(id);
        r.setVerified(verified);
        return restaurantRepository.save(r);
    }
    
    /**
     * Retrieves a list of orders for a restaurant, mapped to the RestaurantOrderDTO.
     * This is the correct method that returns List<RestaurantOrderDTO>.
     */
    public List<RestaurantOrderDTO> getRestaurantOrders(Long id) {
        // Fetch orders for this restaurant
        return orderRepository.findAll().stream()
                .filter(o -> o.getRestaurant() != null && o.getRestaurant().getId().equals(id))
                .map(o -> new RestaurantOrderDTO(
                        o.getId(),
                        o.getSubscription() != null && o.getSubscription().getUser() != null 
                            ? o.getSubscription().getUser().getName() : "N/A",
                        o.getCreatedAt(),
                        o.getStatus().name()
                ))
                .collect(Collectors.toList());
    }
    
    // --- Vacancy Management ---
    
    @Transactional
    public Restaurant updateOccupancy(Long restaurantId, int delta) {
        Restaurant r = getRestaurantById(restaurantId);
        int newOccupancy = r.getCurrentOccupancy() + delta;

        if (newOccupancy < 0) {
            throw new IllegalStateException("Occupancy cannot be negative.");
        }
        if (newOccupancy > r.getMaxCapacity()) {
            throw new IllegalStateException("Restaurant is at maximum capacity of " + r.getMaxCapacity());
        }

        r.setCurrentOccupancy(newOccupancy);
        return restaurantRepository.save(r);
    }

    public boolean isVacant(Long restaurantId) {
        Restaurant r = getRestaurantById(restaurantId);
        return r.getCurrentOccupancy() < r.getMaxCapacity();
    }
    
    // --- Location Discovery ---
    
    /**
     * Finds verified restaurants within a given radius (in kilometers) of the user's location.
     */
    public List<Restaurant> findNearbyRestaurants(Double userLat, Double userLon, double radiusKm) {
        if (userLat == null || userLon == null) {
            // We assume the caller (Controller) should handle missing input, but this check is good.
            throw new IllegalArgumentException("User location (latitude and longitude) is required for proximity search.");
        }

        return restaurantRepository.findAll().stream()
                .filter(Restaurant::isVerified)
                .filter(r -> r.getLatitude() != null && r.getLongitude() != null)
                .filter(r -> calculateDistance(userLat, userLon, r.getLatitude(), r.getLongitude()) <= radiusKm)
                .collect(Collectors.toList());
    }
    
    /**
     * Utility function to calculate distance between two lat/lon points using Haversine formula.
     */
    private double calculateDistance(double lat1, double lon1, double lat2, double lon2) {
        final int R = 6371; // Radius of the Earth in kilometers
        double latDistance = Math.toRadians(lat2 - lat1);
        double lonDistance = Math.toRadians(lon2 - lon1);
        double a = Math.sin(latDistance / 2) * Math.sin(latDistance / 2)
                 + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                 * Math.sin(lonDistance / 2) * Math.sin(lonDistance / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return R * c;
    }
}

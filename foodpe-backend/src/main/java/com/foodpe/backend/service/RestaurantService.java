package com.foodpe.backend.service;

import com.foodpe.backend.controller.RestaurantController.CreateRestaurantRequest;
import com.foodpe.backend.dto.RestaurantOrderDTO;
import com.foodpe.backend.dto.RestaurantResponseDTO;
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
 * verification, and location-based discovery.
 *
 * NOTE: Capacity/Vacancy management is now delegated entirely to CapacityService.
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

    /**
     * Utility method to map a JPA Restaurant entity to a client-facing DTO.
     * Capacity/Occupancy fields are now retrieved via the dedicated CapacityController
     * and are no longer sent directly via this DTO.
     */
    private RestaurantResponseDTO mapToDTO(Restaurant r) {
        return new RestaurantResponseDTO(
            r.getId(),
            r.getName(),
            r.getType(),
            r.getAddress(),
            r.getCity(),
            r.getRating(),
            r.isVerified(),
            r.getLatitude(),
            r.getLongitude()
        );
    }

    // --- Core CRUD Operations ---

    public RestaurantResponseDTO createRestaurant(CreateRestaurantRequest req, Long ownerId) {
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
        Restaurant saved = restaurantRepository.save(r);
        return mapToDTO(saved);
    }
    
    public Restaurant getRestaurantById(Long id) {
        return restaurantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found with ID: " + id));
    }

    public List<RestaurantResponseDTO> getAllRestaurants() {
        return restaurantRepository.findAll().stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }
    
    public List<RestaurantResponseDTO> getVerifiedRestaurants() {
        return restaurantRepository.findAll().stream()
                .filter(Restaurant::isVerified)
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    public List<RestaurantResponseDTO> getRestaurantsByCity(String city) {
        return restaurantRepository.findByCityIgnoreCase(city).stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }
    
    public List<RestaurantResponseDTO> searchRestaurants(String query) {
        if (query == null || query.trim().isEmpty()) {
             return getAllRestaurants();
        }
        
        // This is the fallback/simple search (by city) used when no location is provided
        return restaurantRepository.findByCityIgnoreCase(query).stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }
    
    /**
     * Searches for restaurants by text query (name) and filters results
     * within a specified radius of a given geographic point.
     * This method uses the powerful combined query in the repository.
     */
    public List<RestaurantResponseDTO> searchByTextAndLocation(
            String query,
            Double latitude,
            Double longitude,
            double radiusKm) {
        
        if (latitude == null || longitude == null) {
            throw new IllegalArgumentException("Latitude and Longitude are required for location-based search.");
        }

        // Pass all parameters directly to the flexible repository query
        return restaurantRepository.findByTextAndLocation(query, latitude, longitude, radiusKm)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }
    
    @Transactional
    public RestaurantResponseDTO verifyRestaurant(Long id, boolean verified) {
        Restaurant r = getRestaurantById(id);
        r.setVerified(verified);
        Restaurant updated = restaurantRepository.save(r);
        return mapToDTO(updated); // Convert to DTO before returning
    }
    
    public List<RestaurantOrderDTO> getRestaurantOrders(Long id) {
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
    
    // --- Legacy Vacancy Management and Redundant Location Discovery REMOVED ---
    
    /**
     * Utility function to calculate distance between two lat/lon points using Haversine formula.
     * This remains as it might be used by a custom repository implementation or other services.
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

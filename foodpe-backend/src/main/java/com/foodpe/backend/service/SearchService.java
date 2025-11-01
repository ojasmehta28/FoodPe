package com.foodpe.backend.service;

import com.foodpe.backend.dto.SearchRequest;
import com.foodpe.backend.model.Restaurant;
import com.foodpe.backend.repository.RestaurantRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SearchService {

    private final RestaurantRepository restaurantRepository;

    public SearchService(RestaurantRepository restaurantRepository) {
        this.restaurantRepository = restaurantRepository;
    }

    /**
     * Performs a combined text and geo-location search for restaurants within a 5km radius.
     * @param request DTO containing the search query and location coordinates.
     * @return A list of matching restaurants.
     */
    public List<Restaurant> searchRestaurants(SearchRequest request) {
        
        // The radius is implicitly 5.0 km based on the method documentation.
        final double DEFAULT_RADIUS_KM = 5.0; 
        
        // FIX: Corrected method name to findByTextAndLocation and added the required 4th argument (DEFAULT_RADIUS_KM).
        List<Restaurant> results = restaurantRepository.findByTextAndLocation(
                request.getQuery(),
                request.getLatitude(),
                request.getLongitude(),
                DEFAULT_RADIUS_KM // The missing radius parameter
        );

        // Todo: Map Restaurant entities to a DTO here 
        // to return a filtered, curated response. We return the entity list for simplicity.
        
        return results;
    }
}

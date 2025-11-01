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
        
        // Use the custom repository method for efficient database-level filtering.
        List<Restaurant> results = restaurantRepository.searchByTextAndLocation(
                request.getQuery(),
                request.getLatitude(),
                request.getLongitude()
        );

        // TODO: In a more complex app, you would map these Restaurant entities to a DTO here 
        // to return a filtered, curated response. We return the entity list for simplicity.
        
        return results;
    }
}

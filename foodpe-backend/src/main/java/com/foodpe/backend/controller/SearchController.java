package com.foodpe.backend.controller;

import com.foodpe.backend.dto.SearchRequest;
import com.foodpe.backend.model.Restaurant;
import com.foodpe.backend.service.SearchService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/search")
public class SearchController {

    private final SearchService searchService;

    public SearchController(SearchService searchService) {
        this.searchService = searchService;
    }

    /**
     * Endpoint to search for restaurants based on a query (text) and user location (proximity).
     * Since this involves a complex body (query, lat, lon), we use POST, although GET is also acceptable
     * if parameters are passed as RequestParams.
     * @param request The search criteria including query string, latitude, and longitude.
     * @return A list of matching Restaurant objects.
     */
    @PostMapping("/restaurants")
    public ResponseEntity<List<Restaurant>> searchRestaurants(@Valid @RequestBody SearchRequest request) {
        
        List<Restaurant> results = searchService.searchRestaurants(request);

        if (results.isEmpty()) {
            // Return 204 No Content if no results match the criteria
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.ok(results);
    }
}

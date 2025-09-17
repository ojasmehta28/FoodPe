package com.foodpe.backend.controller;

import com.foodpe.backend.model.Restaurant;
import com.foodpe.backend.repository.RestaurantRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/restaurants")
public class RestaurantController {

    private final RestaurantRepository restaurantRepository;

    public RestaurantController(RestaurantRepository restaurantRepository) {
        this.restaurantRepository = restaurantRepository;
    }

    // DTO for create: client cannot send id
    public static class CreateRestaurantRequest {
        public String name;
        public String type;
        public String address;
        public String city;
        public Double rating;
    }

    // POST /api/restaurants  -> create new restaurant (no id from client)
    @PostMapping
    public ResponseEntity<Restaurant> addRestaurant(@RequestBody CreateRestaurantRequest req) {
        Restaurant r = new Restaurant();
        r.setName(req.name);
        r.setType(req.type);
        r.setAddress(req.address);
        r.setCity(req.city);
        r.setRating(req.rating == null ? 0.0 : req.rating);
        // Important: r.getId() is null here; save() will INSERT
        Restaurant saved = restaurantRepository.save(r);
        return ResponseEntity.ok(saved);
    }

    // GET /api/restaurants/all
    @GetMapping("/all")
    public List<Restaurant> getAllRestaurants() {
        return restaurantRepository.findAll();
    }

    // GET /api/restaurants/city/{city}
    @GetMapping("/city/{city}")
    public List<Restaurant> getByCity(@PathVariable String city) {
        return restaurantRepository.findByCityIgnoreCase(city);
    }
}

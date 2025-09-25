package com.foodpe.backend.controller;

import com.foodpe.backend.model.Order;
import com.foodpe.backend.model.Restaurant;
import com.foodpe.backend.repository.OrderRepository;
import com.foodpe.backend.repository.RestaurantRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/restaurants")
public class RestaurantController {

    private final RestaurantRepository restaurantRepository;
    private final OrderRepository orderRepository;

    public RestaurantController(RestaurantRepository restaurantRepository,
                                OrderRepository orderRepository) {
        this.restaurantRepository = restaurantRepository;
        this.orderRepository = orderRepository;
    }

    // DTO for create: client cannot send id
    public static class CreateRestaurantRequest {
        public String name;
        public String type;
        public String address;
        public String city;
        public Double rating;
    }

    // -------------------------
    // Create new restaurant
    // -------------------------
    @PostMapping
    public ResponseEntity<Restaurant> addRestaurant(@RequestBody CreateRestaurantRequest req) {
        Restaurant r = new Restaurant();
        r.setName(req.name);
        r.setType(req.type);
        r.setAddress(req.address);
        r.setCity(req.city);
        r.setRating(req.rating == null ? 0.0 : req.rating);
        r.setVerified(false); // new restaurants start unverified
        Restaurant saved = restaurantRepository.save(r);
        return ResponseEntity.ok(saved);
    }

    // -------------------------
    // Get all restaurants
    // -------------------------
    @GetMapping("/all")
    public List<Restaurant> getAllRestaurants() {
        return restaurantRepository.findAll();
    }

    // -------------------------
    // Get restaurants by city
    // -------------------------
    @GetMapping("/city/{city}")
    public List<Restaurant> getByCity(@PathVariable String city) {
        return restaurantRepository.findByCityIgnoreCase(city);
    }

    // -------------------------
    // Get only verified restaurants
    // -------------------------
    @GetMapping("/verified")
    public List<Restaurant> getVerifiedRestaurants() {
        return restaurantRepository.findAll()
                .stream()
                .filter(Restaurant::isVerified)
                .toList();
    }

    // -------------------------
    // Verify/unverify restaurant (admin action)
    // -------------------------
    @PutMapping("/{id}/verify")
    public ResponseEntity<?> verifyRestaurant(@PathVariable Long id, @RequestParam boolean verified) {
        Restaurant r = restaurantRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Restaurant not found"));
        r.setVerified(verified);
        restaurantRepository.save(r);
        return ResponseEntity.ok(
                String.format("Restaurant %s has been %s", r.getName(), verified ? "verified" : "unverified")
        );
    }

    // -------------------------
    // Get orders served at this restaurant (for owner dashboard/reporting)
    // -------------------------
    @GetMapping("/{id}/orders")
    public List<Order> getRestaurantOrders(@PathVariable Long id) {
        Restaurant r = restaurantRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Restaurant not found"));
        return orderRepository.findAll()
                .stream()
                .filter(o -> o.getRestaurant() != null && o.getRestaurant().getId().equals(id))
                .toList();
    }
}

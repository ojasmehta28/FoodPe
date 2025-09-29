package com.foodpe.backend.controller;

import com.foodpe.backend.model.Order;
import com.foodpe.backend.repository.OrderRepository;
import com.foodpe.backend.repository.RestaurantRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/restaurant-dashboard")
public class RestaurantDashboardController {

    private final OrderRepository orderRepository;
    private final RestaurantRepository restaurantRepository;

    public RestaurantDashboardController(OrderRepository orderRepository, RestaurantRepository restaurantRepository) {
        this.orderRepository = orderRepository;
        this.restaurantRepository = restaurantRepository;
    }

    // ✅ Get all scans (orders) for a restaurant
    @GetMapping("/{restaurantId}/orders")
    public List<Order> getRestaurantOrders(@PathVariable Long restaurantId) {
        return orderRepository.findAll().stream()
                .filter(o -> o.getRestaurant() != null && o.getRestaurant().getId().equals(restaurantId))
                .toList();
    }
}

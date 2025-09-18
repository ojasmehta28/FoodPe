package com.foodpe.backend.controller;

import com.foodpe.backend.model.Order;
import com.foodpe.backend.repository.OrderRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderRepository orderRepository;

    public OrderController(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    // ✅ Get all orders (Admin)
    @GetMapping
    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    // ✅ Get orders for a user
    @GetMapping("/user/{userId}")
    public List<Order> getOrdersByUser(@PathVariable Long userId) {
        return orderRepository.findAll().stream()
                .filter(o -> o.getSubscription().getUser().getId().equals(userId))
                .toList();
    }

    // ✅ Get orders for a restaurant
    @GetMapping("/restaurant/{restaurantId}")
    public List<Order> getOrdersByRestaurant(@PathVariable Long restaurantId) {
        return orderRepository.findAll().stream()
                .filter(o -> o.getRestaurant().getId().equals(restaurantId))
                .toList();
    }
}

package com.foodpe.backend.controller;

import com.foodpe.backend.dto.OrderRequestDTO;
import com.foodpe.backend.dto.OrderResponseDTO;
import com.foodpe.backend.exception.ResourceNotFoundException;
import com.foodpe.backend.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

import java.util.List;

/**
 * REST Controller for managing user orders and meal redemptions (through OrderService).
 */
@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    @Autowired
    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    /**
     * Endpoint to place a new order. This is the main transactional method for both paid orders
     * and subscription redemptions.
     * URL: POST /api/orders
     */
    @PostMapping
    public ResponseEntity<OrderResponseDTO> placeOrder(@Valid @RequestBody OrderRequestDTO request) {
        try {
            OrderResponseDTO response = orderService.placeOrder(request);
            return new ResponseEntity<>(response, HttpStatus.CREATED);
        } catch (ResourceNotFoundException e) {
            // Catches errors when User, Restaurant, or Menu item is not found (404)
            return new ResponseEntity<>(null, HttpStatus.NOT_FOUND);
        } catch (IllegalStateException e) {
            // Catches errors related to subscription business rules (e.g., daily limit reached, no remaining meals)
            // Returns 400 Bad Request to indicate a client business violation.
            System.err.println("Order placement failed due to business logic: " + e.getMessage());
            return new ResponseEntity<>(null, HttpStatus.BAD_REQUEST);
        }
    }

    /**
     * Get a single order by its ID, ensuring it belongs to the authenticated user.
     * URL: GET /api/orders/{orderId}/user/{userId}
     */
    @GetMapping("/{orderId}/user/{userId}")
    public ResponseEntity<OrderResponseDTO> getOrderById(@PathVariable Long orderId, @PathVariable Long userId) {
        try {
            OrderResponseDTO order = orderService.getOrderById(orderId, userId);
            return ResponseEntity.ok(order);
        } catch (ResourceNotFoundException e) {
            return new ResponseEntity<>(null, HttpStatus.NOT_FOUND);
        } catch (IllegalStateException e) {
             // Access denied if order doesn't belong to user (403 Forbidden)
            return new ResponseEntity<>(null, HttpStatus.FORBIDDEN);
        }
    }

    /**
     * Get all orders placed by a specific user.
     * URL: GET /api/orders/user/{userId}
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<OrderResponseDTO>> getUserOrders(@PathVariable Long userId) {
        try {
            List<OrderResponseDTO> orders = orderService.getOrdersByUserId(userId);
            return ResponseEntity.ok(orders);
        } catch (ResourceNotFoundException e) {
            return new ResponseEntity<>(null, HttpStatus.NOT_FOUND);
        }
    }
}

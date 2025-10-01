package com.foodpe.backend.controller;

import com.foodpe.backend.dto.RestaurantDashboardResponseDTO;
import com.foodpe.backend.model.Order;
import com.foodpe.backend.model.OrderStatus;
import com.foodpe.backend.repository.OrderRepository;
import com.foodpe.backend.repository.RestaurantRepository;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/restaurant-dashboard")
public class RestaurantDashboardController {

    private final OrderRepository orderRepository;
    private final RestaurantRepository restaurantRepository;

    public RestaurantDashboardController(OrderRepository orderRepository,
                                         RestaurantRepository restaurantRepository) {
        this.orderRepository = orderRepository;
        this.restaurantRepository = restaurantRepository;
    }

    // ✅ Restaurant Dashboard API
    @GetMapping("/{restaurantId}")
    public RestaurantDashboardResponseDTO getRestaurantDashboard(@PathVariable Long restaurantId) {
        // Fetch all orders for this restaurant
        List<Order> orders = orderRepository.findAll().stream()
                .filter(o -> o.getRestaurant() != null && o.getRestaurant().getId().equals(restaurantId))
                .collect(Collectors.toList());

        // Aggregations
        int totalOrders = orders.size();
        int successfulOrders = (int) orders.stream()
                .filter(o -> o.getStatus() == OrderStatus.COMPLETED)
                .count();

        BigDecimal totalEarnings = orders.stream()
                .filter(o -> o.getStatus() == OrderStatus.COMPLETED)
                .map(o -> o.getTotalAmount() != null ? o.getTotalAmount() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Recent orders (latest 5)
        List<RestaurantDashboardResponseDTO.OrderSummary> recentOrders = orders.stream()
                .sorted(Comparator.comparing(Order::getCreatedAt).reversed())
                .limit(5)
                .map(o -> {
                    RestaurantDashboardResponseDTO.OrderSummary summary =
                            new RestaurantDashboardResponseDTO.OrderSummary();
                    summary.orderId = o.getId();
                    summary.userId = (o.getSubscription() != null && o.getSubscription().getUser() != null)
                            ? o.getSubscription().getUser().getId() : null;
                    summary.userName = (o.getSubscription() != null && o.getSubscription().getUser() != null)
                            ? o.getSubscription().getUser().getName() : null;
                    summary.status = (o.getStatus() != null) ? o.getStatus().name() : null;
                    summary.createdAt = (o.getCreatedAt() != null) ? o.getCreatedAt().toString() : null;
                    summary.amount = (o.getTotalAmount() != null) ? o.getTotalAmount().doubleValue() : 0.0;
                    return summary;
                })
                .collect(Collectors.toList());

        // Build DTO
        RestaurantDashboardResponseDTO dto = new RestaurantDashboardResponseDTO();
        dto.setRestaurantId(restaurantId);
        dto.setRestaurantName(
                restaurantRepository.findById(restaurantId)
                        .map(r -> r.getName())
                        .orElse("Unknown Restaurant")
        );
        dto.setTotalOrders(totalOrders);
        dto.setSuccessfulOrders(successfulOrders);
        dto.setTotalEarnings(totalEarnings);
        dto.setRecentOrders(recentOrders);

        return dto;
    }
}

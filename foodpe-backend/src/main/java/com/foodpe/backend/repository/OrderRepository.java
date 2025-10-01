package com.foodpe.backend.repository;

import com.foodpe.backend.model.Order;
import com.foodpe.backend.model.Subscription;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findBySubscriptionAndOrderTimeBetween(
            Subscription subscription,
            LocalDate startOfDay,
            LocalDate endOfDay
    );
    List<Order> findByRestaurantId(Long restaurantId);
    Optional<Order> findByIdAndRestaurantId(Long id, Long restaurantId);
    List<Order> findBySubscriptionUserId(Long userId);
}

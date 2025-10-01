package com.foodpe.backend.repository;

import com.foodpe.backend.model.Order;
import com.foodpe.backend.model.OrderStatus;
import com.foodpe.backend.model.Restaurant;
import com.foodpe.backend.model.Subscription;
import com.foodpe.backend.model.User;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findBySubscriptionAndOrderTimeBetween(
            Subscription subscription,
            LocalDateTime startOfDay,
            LocalDateTime endOfDay
    );
    List<Order> findByRestaurantId(Long restaurantId);
    Optional<Order> findByIdAndRestaurantId(Long id, Long restaurantId);
    List<Order> findBySubscriptionUserId(Long userId);
    List<Order> findByUserId(Long userId);

    /**
     * Finds all orders placed by a specific user, sorted by creation date descending.
     */
    List<Order> findByUserOrderByCreatedAtDesc(User user);

    /**
     * Finds all orders for a specific user filtered by status.
     */
    List<Order> findByUserAndStatus(User user, OrderStatus status);

    /**
     * Finds all orders received by a specific restaurant, sorted by creation date descending.
     */
    List<Order> findByRestaurantOrderByCreatedAtDesc(Restaurant restaurant);

    /**
     * Finds all unpaid orders for a specific user.
     */
    List<Order> findByUserAndPaidFalse(User user);

    /**
     * Finds orders for a restaurant within a specific time range (using LocalDateTime for precision).
     */
    @Query("SELECT o FROM Order o WHERE o.restaurant.id = :restaurantId " +
           "AND o.createdAt BETWEEN :startDate AND :endDate " +
           "ORDER BY o.createdAt ASC")
    List<Order> findOrdersByRestaurantAndDateRange(
        @Param("restaurantId") Long restaurantId,
        @Param("startDate") LocalDateTime startDate,
        @Param("endDate") LocalDateTime endDate
    );

    /**
     * Finds orders associated with a specific subscription.
     */
    @Query("SELECT o FROM Order o WHERE o.subscription.id = :subscriptionId")
    List<Order> findBySubscriptionId(@Param("subscriptionId") Long subscriptionId);
}

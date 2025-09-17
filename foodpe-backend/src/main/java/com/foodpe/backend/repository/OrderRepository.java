package com.foodpe.backend.repository;

import com.foodpe.backend.model.Order;
import com.foodpe.backend.model.Subscription;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findBySubscriptionAndOrderTimeBetween(
            Subscription subscription,
            LocalDate startOfDay,
            LocalDate endOfDay
    );
}

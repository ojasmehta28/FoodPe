package com.foodpe.backend.repository;

import com.foodpe.backend.model.Subscription;
import com.foodpe.backend.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface SubscriptionRepository extends JpaRepository<Subscription, Long> {
    List<Subscription> findByUser(User user);
}

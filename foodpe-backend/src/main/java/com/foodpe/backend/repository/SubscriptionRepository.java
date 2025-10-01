package com.foodpe.backend.repository;

import com.foodpe.backend.model.Subscription;
import com.foodpe.backend.model.Wallet;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import jakarta.persistence.LockModeType;
import java.time.LocalDate;
import java.util.Optional;
import java.util.List;

@Repository
public interface SubscriptionRepository extends JpaRepository<Subscription, Long> {

    // find by id with PESSIMISTIC_WRITE lock to avoid concurrent scans consuming multiple meals
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from Subscription s where s.id = :id")
    Optional<Subscription> findByIdForUpdate(@Param("id") Long id);

    List<Subscription> findByUserId(Long userId);

    /**
     * Finds all active subscriptions for a user on a given date.
     * Status must be ACTIVE and the current date must fall between start and end date.
     * NOTE: We assume SubscriptionStatus exists and has 'ACTIVE' enum value.
     */
    @Query("SELECT s FROM Subscription s WHERE s.user.id = :userId " +
           "AND s.status = 'ACTIVE' " +
           "AND s.startDate <= :today " +
           "AND s.endDate >= :today")
    List<Subscription> findActiveSubscriptions(
        @Param("userId") Long userId, 
        @Param("today") LocalDate today
    );
}

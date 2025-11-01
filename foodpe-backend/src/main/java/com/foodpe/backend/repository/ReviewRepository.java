package com.foodpe.backend.repository;

import com.foodpe.backend.model.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository for Review entity data access.
 */
@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {

    /**
     * Finds all reviews belonging to a specific restaurant, ordered by creation date (newest first).
     * @param restaurantId The ID of the restaurant.
     * @return List of Review objects.
     */
    List<Review> findByRestaurantIdOrderByCreatedAtDesc(Long restaurantId);
    
    /**
     * Finds all reviews for a specific restaurant, needed for average calculation.
     * @param restaurantId The ID of the restaurant.
     * @return List of Review objects.
     */
    List<Review> findByRestaurantId(Long restaurantId);
}

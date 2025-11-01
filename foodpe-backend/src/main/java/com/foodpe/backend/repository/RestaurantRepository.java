package com.foodpe.backend.repository;

import com.foodpe.backend.model.Restaurant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RestaurantRepository extends JpaRepository<Restaurant, Long> {
    List<Restaurant> findByCityIgnoreCase(String city);

    /**
     * Searches for restaurants based on a text query across name, and filters 
     * results to those within the specified radius (:radiusKm) of the user's location.
     * * FIX: The query now uses the ':radiusKm' parameter instead of hardcoding 5.0 km,
     * and allows the text search part to be optional (using IS NULL check).
     * This query uses the Haversine formula implemented in HQL/SQL math functions 
     * (6371 = Radius of Earth in Kilometers)
     */
    @Query(value = "SELECT r FROM Restaurant r " +
            // If the query parameter is NULL or empty, the entire first condition evaluates to TRUE
            "WHERE (:#{#query} IS NULL OR :#{#query} = '' OR LOWER(r.name) LIKE LOWER(CONCAT('%', :query, '%'))) " +
            "AND (6371 * acos(cos(radians(:latitude)) * cos(radians(r.latitude)) * cos(radians(r.longitude) - radians(:longitude)) " +
            "+ sin(radians(:latitude)) * sin(radians(r.latitude)))) < :radiusKm")
    List<Restaurant> findByTextAndLocation(
            @Param("query") String query,
            @Param("latitude") double latitude,
            @Param("longitude") double longitude,
            @Param("radiusKm") double radiusKm // Dynamic radius parameter
    );
}

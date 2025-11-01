package com.foodpe.backend.controller;

import com.foodpe.backend.dto.ReviewRequestDTO;
import com.foodpe.backend.dto.ReviewResponseDTO;
import com.foodpe.backend.service.ReviewService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller for managing restaurant reviews.
 */
@RestController
@RequestMapping("/api/v1/restaurants")
public class ReviewController {

    private final ReviewService reviewService;

    @Autowired
    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    /**
     * POST endpoint to allow a user to submit a review for a specific restaurant.
     * URL Structure: /api/v1/restaurants/{restaurantId}/reviews/user/{userId}
     * @param restaurantId The ID of the restaurant being reviewed.
     * @param userId The ID of the user submitting the review.
     * @param requestDTO The rating and comment data.
     * @return The created review details.
     */
    @PostMapping("/{restaurantId}/reviews/user/{userId}")
    public ResponseEntity<ReviewResponseDTO> submitReview(
            @PathVariable Long restaurantId,
            @PathVariable Long userId,
            @Valid @RequestBody ReviewRequestDTO requestDTO) {

        ReviewResponseDTO responseDTO = reviewService.submitReview(userId, restaurantId, requestDTO);
        return new ResponseEntity<>(responseDTO, HttpStatus.CREATED);
    }

    /**
     * GET endpoint to fetch all reviews for a specific restaurant, ordered by newest first.
     * URL Structure: /api/v1/restaurants/{restaurantId}/reviews
     * @param restaurantId The ID of the restaurant.
     * @return A list of reviews for the given restaurant.
     */
    @GetMapping("/{restaurantId}/reviews")
    public ResponseEntity<List<ReviewResponseDTO>> getReviews(
            @PathVariable Long restaurantId) {

        List<ReviewResponseDTO> reviews = reviewService.getReviewsByRestaurantId(restaurantId);
        return ResponseEntity.ok(reviews);
    }
}

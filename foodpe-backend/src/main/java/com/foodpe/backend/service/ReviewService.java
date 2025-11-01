package com.foodpe.backend.service;

import com.foodpe.backend.dto.ReviewRequestDTO;
import com.foodpe.backend.dto.ReviewResponseDTO;
import com.foodpe.backend.exception.ResourceNotFoundException;
import com.foodpe.backend.model.Restaurant;
import com.foodpe.backend.model.Review;
import com.foodpe.backend.model.User;
import com.foodpe.backend.repository.RestaurantRepository;
import com.foodpe.backend.repository.ReviewRepository;
import com.foodpe.backend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service layer for managing reviews, including submission and average rating updates.
 */
@Service
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final RestaurantRepository restaurantRepository;
    private final UserRepository userRepository;

    @Autowired
    public ReviewService(ReviewRepository reviewRepository, RestaurantRepository restaurantRepository, UserRepository userRepository) {
        this.reviewRepository = reviewRepository;
        this.restaurantRepository = restaurantRepository;
        this.userRepository = userRepository;
    }

    /**
     * Submits a new review and updates the restaurant's average rating in the same transaction.
     * @param userId ID of the user submitting the review.
     * @param restaurantId ID of the restaurant being reviewed.
     * @param requestDTO The review data.
     * @return The response DTO for the newly created review.
     */
    @Transactional
    public ReviewResponseDTO submitReview(Long userId, Long restaurantId, ReviewRequestDTO requestDTO) {
        // 1. Fetch User and Restaurant (or throw ResourceNotFoundException)
        User reviewer = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + userId));

        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found with ID: " + restaurantId));

        // 2. Create and Save the Review Entity
        Review review = new Review();
        review.setReviewer(reviewer);
        review.setRestaurant(restaurant);
        review.setRating(requestDTO.getRating());
        review.setComment(requestDTO.getComment());

        Review savedReview = reviewRepository.save(review);

        // 3. Update the Restaurant's Average Rating
        updateRestaurantAverageRating(restaurant);
        
        // 4. Convert and Return Response DTO
        return convertToResponseDTO(savedReview);
    }

    /**
     * Calculates the new average rating and updates the Restaurant entity.
     * @param restaurant The restaurant entity to update.
     */
    private void updateRestaurantAverageRating(Restaurant restaurant) {
        // Fetch all reviews for the restaurant
        List<Review> reviews = reviewRepository.findByRestaurantId(restaurant.getId());

        if (reviews.isEmpty()) {
            restaurant.setRating(0.0);
        } else {
            // Calculate the average rating (which is a double)
            double averageRating = reviews.stream()
                .mapToInt(Review::getRating)
                .average()
                .orElse(0.0);
            
            // Round to one decimal place for cleaner display/storage (e.g., 4.2)
            double roundedAverage = Math.round(averageRating * 10.0) / 10.0;
            restaurant.setRating(roundedAverage);
        }
        
        // Save the updated rating back to the database
        restaurantRepository.save(restaurant);
    }

    /**
     * Retrieves all reviews for a specific restaurant.
     * @param restaurantId The ID of the restaurant.
     * @return A list of response DTOs.
     */
    public List<ReviewResponseDTO> getReviewsByRestaurantId(Long restaurantId) {
        // Ensure the restaurant exists before fetching reviews
        restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found with ID: " + restaurantId));
                
        List<Review> reviews = reviewRepository.findByRestaurantIdOrderByCreatedAtDesc(restaurantId);

        // Convert and return the list
        return reviews.stream()
                .map(this::convertToResponseDTO)
                .collect(Collectors.toList());
    }

    /**
     * Utility method to convert Review entity to ReviewResponseDTO.
     */
    private ReviewResponseDTO convertToResponseDTO(Review review) {
        // Assumes User entity has a getName() method
        String reviewerName = review.getReviewer().getName(); 
        
        return new ReviewResponseDTO(
            review.getId(),
            review.getReviewer().getId(),
            reviewerName,
            review.getRating(),
            review.getComment(),
            review.getCreatedAt(),
            review.getRestaurant().getId()
        );
    }
}

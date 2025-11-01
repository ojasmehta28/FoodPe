package com.foodpe.backend.dto;

import java.time.LocalDateTime;

/**
 * DTO for sending review data back to the client, including reviewer details.
 */
public class ReviewResponseDTO {

    private Long id;
    private Long reviewerId;
    private String reviewerName; // Extracted from User entity
    private Integer rating;
    private String comment;
    private LocalDateTime createdAt;
    private Long restaurantId;

    // All-fields Constructor
    public ReviewResponseDTO(Long id, Long reviewerId, String reviewerName, Integer rating, String comment, LocalDateTime createdAt, Long restaurantId) {
        this.id = id;
        this.reviewerId = reviewerId;
        this.reviewerName = reviewerName;
        this.rating = rating;
        this.comment = comment;
        this.createdAt = createdAt;
        this.restaurantId = restaurantId;
    }

    // Getters
    public Long getId() { return id; }
    public Long getReviewerId() { return reviewerId; }
    public String getReviewerName() { return reviewerName; }
    public Integer getRating() { return rating; }
    public String getComment() { return comment; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public Long getRestaurantId() { return restaurantId; }
}

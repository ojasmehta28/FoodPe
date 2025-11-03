package com.foodpe.backend.dto;

/**
 * DTO for sending the current capacity status back to the client.
 */
public record CapacityResponseDTO(
    Long restaurantId,
    int maxCapacity,
    int currentOccupancy
) {}

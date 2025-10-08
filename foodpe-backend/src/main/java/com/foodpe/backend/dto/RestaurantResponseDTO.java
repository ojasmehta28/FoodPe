package com.foodpe.backend.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

/**
 * Data Transfer Object (DTO) used for sending restaurant information 
 * back to the client. This prevents serialization errors related to 
 * Hibernate lazy loading and controls exactly what data is exposed.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RestaurantResponseDTO {
    
    private Long id;
    private String name;
    private String type;
    private String address;
    private String city;
    private Double rating;
    private Boolean isVerified;
    private Double latitude;
    private Double longitude;
    private Integer currentOccupancy;
    
    // Note: We avoid including the 'owner' entity directly to prevent 
    // circular references and serialization issues. If the owner's name 
    // is needed, you would include a simple 'ownerName' or 'ownerId' field here.
}

package com.foodpe.backend.dto;

/**
 * Data Transfer Object (DTO) for safely exposing Restaurant data to the client.
 * Using a DTO prevents Hibernate proxy/lazy-loading errors and controls
 * exactly which fields are serialized.
 */
public class RestaurantResponseDTO {

    private Long id;
    private String name;
    private String type;
    private String address;
    private String city;
    private Double rating; 
    private boolean isVerified;
    private Double latitude;
    private Double longitude;
    private Integer currentOccupancy; // Kept as a field, but removed from constructor

    /**
     * Corrected Parameterized Constructor (9 arguments):
     * The signature now exactly matches the types passed in the service's mapToDTO method.
     */
    public RestaurantResponseDTO(
        Long id, 
        String name, 
        String type, 
        String address, 
        String city, 
        double rating, // Accepts primitive 'double' to match r.getRating()
        boolean isVerified, 
        Double latitude, 
        Double longitude) {
        
        this.id = id;
        this.name = name;
        this.type = type;
        this.address = address;
        this.city = city;
        this.rating = rating; // Primitive double is auto-boxed to Double
        this.isVerified = isVerified;
        this.latitude = latitude;
        this.longitude = longitude;
        // currentOccupancy defaults to null or can be set via a setter later
    }

    // Default no-argument constructor (Good practice for JSON deserialization)
    public RestaurantResponseDTO() {
    }

    // --- Standard Getters and Setters ---
    // (Getters and Setters for all fields, including currentOccupancy, are preserved)

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public Double getRating() { return rating; }
    public void setRating(Double rating) { this.rating = rating; }
    public boolean isVerified() { return isVerified; } // Renamed to isVerified() convention
    public void setIsVerified(boolean isVerified) { this.isVerified = isVerified; }
    public Double getLatitude() { return latitude; }
    public void setLatitude(Double latitude) { this.latitude = latitude; }
    public Double getLongitude() { return longitude; }
    public void setLongitude(Double longitude) { this.longitude = longitude; }
    public Integer getCurrentOccupancy() { return currentOccupancy; }
    public void setCurrentOccupancy(Integer currentOccupancy) { this.currentOccupancy = currentOccupancy; }
}

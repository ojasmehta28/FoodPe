package com.foodpe.backend.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Custom exception to signal that a requested resource (e.g., User, Restaurant, Order) 
 * could not be found in the database.
 * * The @ResponseStatus annotation automatically maps this exception to an HTTP 404 (Not Found) 
 * response when thrown from a Spring REST controller.
 */
@ResponseStatus(HttpStatus.NOT_FOUND)
public class ResourceNotFoundException extends RuntimeException {

    /**
     * Constructs a new ResourceNotFoundException with the specified detail message.
     * @param message The detail message (e.g., "User not found with ID: 5").
     */
    public ResourceNotFoundException(String message) {
        super(message);
    }
}

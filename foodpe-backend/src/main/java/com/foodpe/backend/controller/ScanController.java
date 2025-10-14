package com.foodpe.backend.controller;

import com.foodpe.backend.dto.MealScanRequest;
import com.foodpe.backend.dto.ScanResponseDTO;
import com.foodpe.backend.service.SubscriptionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus; // Import HttpStatus
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/scan")
public class ScanController {

    private final SubscriptionService subscriptionService;

    public ScanController(SubscriptionService subscriptionService) {
        this.subscriptionService = subscriptionService;
    }

    // ✅ QR Scan endpoint
    @PostMapping
    public ResponseEntity<?> scanMeal(@Valid @RequestBody MealScanRequest request) {
        try {
            // Success path
            ScanResponseDTO response = subscriptionService.scanMeal(request);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            // Error handling path for exceptions thrown by the service layer
            String errorMessage = e.getMessage();
            
            // 1. Handle Not Found (404) exceptions
            if (errorMessage.contains("Subscription not found") || errorMessage.contains("Restaurant not found")) {
                // Returns 404 Not Found with the specific error message
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorMessage);
            }
            
            // 2. Handle Logical/Validation Errors (400)
            if (errorMessage.contains("Daily meal limit reached") || 
                errorMessage.contains("No meals remaining") || 
                errorMessage.contains("Subscription is not active") ||
                errorMessage.contains("Subscription does not belong to this user") ||
                errorMessage.contains("is required")) {
                // Returns 400 Bad Request for business logic failures
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorMessage);
            }
            
            // 3. Fallback for other unexpected RuntimeExceptions
            // Note: Data integrity issues (like the foreign key violation in the previous step) 
            // often require a higher-level exception handler (ControllerAdvice) 
            // for perfect status mapping, but this covers most business logic errors.
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("An unexpected server error occurred: " + errorMessage);
        }
    }
}

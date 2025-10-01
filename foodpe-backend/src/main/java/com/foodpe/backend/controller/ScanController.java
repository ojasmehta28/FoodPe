package com.foodpe.backend.controller;

import com.foodpe.backend.dto.MealScanRequest;
import com.foodpe.backend.dto.ScanResponseDTO;
import com.foodpe.backend.service.SubscriptionService;
import jakarta.validation.Valid;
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
    public ResponseEntity<ScanResponseDTO> scanMeal(@Valid @RequestBody MealScanRequest request) {
        ScanResponseDTO response = subscriptionService.scanMeal(request);
        return ResponseEntity.ok(response);
    }
}

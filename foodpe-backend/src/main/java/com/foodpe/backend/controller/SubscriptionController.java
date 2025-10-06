package com.foodpe.backend.controller;

import com.foodpe.backend.dto.MealScanRequest;
import com.foodpe.backend.dto.ScanResponseDTO;
import com.foodpe.backend.dto.SubscriptionRequest;
import com.foodpe.backend.dto.SubscriptionResponseDTO;
import com.foodpe.backend.model.Subscription;
import com.foodpe.backend.service.SubscriptionService;
import com.foodpe.backend.repository.SubscriptionRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/subscriptions")
public class SubscriptionController {

    private final SubscriptionService subscriptionService;
    private final SubscriptionRepository subscriptionRepository;

    // Removed other repositories (UserRepository, WalletRepository, etc.) 
    // as they are now used only within the SubscriptionService.
    public SubscriptionController(SubscriptionService subscriptionService,
                                  SubscriptionRepository subscriptionRepository) {
        this.subscriptionService = subscriptionService;
        this.subscriptionRepository = subscriptionRepository;
    }

    // -------------------------
    // Create new subscription (handled by Service)
    // -------------------------
    @PostMapping
    public SubscriptionResponseDTO createSubscription(@RequestBody SubscriptionRequest request) {
        return subscriptionService.createSubscription(request);
    }

    // -------------------------
    // Get subscription by id (Repository read access is fine)
    // -------------------------
    @GetMapping("/{id}")
    public Subscription getSubscription(@PathVariable Long id) {
        return subscriptionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Subscription not found with id: " + id));
    }
    
    // -------------------------
    // Get all subscriptions for a user (Repository read access is fine)
    // -------------------------
    @GetMapping("/user/{userId}")
    public List<Subscription> getUserSubscriptions(@PathVariable Long userId) {
        return subscriptionRepository.findByUserId(userId);
    }

    // -------------------------
    // Pause subscription (delegated to Service)
    // -------------------------
    @PutMapping("/{id}/pause")
    public Subscription pauseSubscription(@PathVariable Long id) {
        return subscriptionService.pauseSubscription(id);
    }

    // -------------------------
    // Resume subscription (delegated to Service)
    // -------------------------
    @PutMapping("/{id}/resume")
    public Subscription resumeSubscription(@PathVariable Long id) {
        return subscriptionService.resumeSubscription(id);
    }

    // -------------------------
    // Cancel subscription (delegated to Service)
    // -------------------------
    @PutMapping("/{id}/cancel")
    public Subscription cancelSubscription(@PathVariable Long id) {
        return subscriptionService.cancelSubscription(id);
    }
    
    // -------------------------
    // QR Scan (Meal Redemption - delegated to Service)
    // Replaced the old /api/scan endpoint logic and moved it here for consolidation
    // -------------------------
    @PostMapping("/scan")
    public ResponseEntity<ScanResponseDTO> scanMeal(@Valid @RequestBody MealScanRequest request) {
        ScanResponseDTO response = subscriptionService.scanMeal(request);
        return ResponseEntity.ok(response);
    }
    
    // Endpoints that require complex filtering (like getSubscribedUsers, 
    // getActiveSubscribedUsers, getActiveSubscriptions, getUserOrders) are now 
    // removed from the controller and implemented as dedicated methods 
    // in the SubscriptionService or OrderService and exposed via the appropriate controllers/DTOs.
}

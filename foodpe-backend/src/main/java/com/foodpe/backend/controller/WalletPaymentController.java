package com.foodpe.backend.controller;

import com.foodpe.backend.exception.ResourceNotFoundException;
import com.foodpe.backend.model.Subscription;
import com.foodpe.backend.service.WalletService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;

/**
 * Handles subscription payment using wallet balance.
 * All core transaction logic is delegated to the WalletService.
 */
@RestController
@RequestMapping("/api/wallet-payments")
public class WalletPaymentController {

    private final WalletService walletService;

    @Autowired
    public WalletPaymentController(WalletService walletService) {
        this.walletService = walletService;
    }

    /**
     * Pay for subscription using wallet balance.
     * POST /api/wallet-payments/pay?userId=...&subscriptionId=...&amount=...
     */
    @PostMapping("/pay")
    public ResponseEntity<?> payWithWallet(@RequestParam Long userId,
                                           @RequestParam Long subscriptionId,
                                           @RequestParam BigDecimal amount) {
        try {
            // Delegate the entire payment and subscription update process to the service.
            Subscription updatedSubscription = walletService.payForSubscription(userId, subscriptionId, amount);

            // Fetch final wallet balance after deduction
            BigDecimal newBalance = walletService.getBalance(userId);

            HashMap<String, Object> response = new HashMap<>();
            response.put("message", "Payment successful & subscription updated");
            response.put("walletBalance", newBalance);
            response.put("subscriptionId", updatedSubscription.getId());
            response.put("remainingMeals", updatedSubscription.getRemainingMeals());

            return ResponseEntity.ok(response);
            
        } catch (IllegalStateException e) {
            // Handle insufficient balance or other transactional errors
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (ResourceNotFoundException e) {
            // Handle User/Subscription not found errors
            return ResponseEntity.status(404).body(e.getMessage());
        } catch (Exception e) {
            // General server error
            return ResponseEntity.internalServerError().body("An unexpected error occurred during payment.");
        }
    }
}

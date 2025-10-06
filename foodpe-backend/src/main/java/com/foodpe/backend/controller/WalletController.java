package com.foodpe.backend.controller;

import com.foodpe.backend.dto.WalletRequestDTO;
import com.foodpe.backend.dto.WalletResponseDTO;
import com.foodpe.backend.model.Wallet;
import com.foodpe.backend.service.WalletService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

/**
 * Handles basic wallet operations: Get Balance and Top-up.
 * All core logic is now delegated to the WalletService.
 */
@RestController
@RequestMapping("/api/wallet")
public class WalletController {

    private final WalletService walletService;

    @Autowired
    public WalletController(WalletService walletService) {
        this.walletService = walletService;
    }

    /**
     * Fetches current wallet balance and details. Creates wallet if missing.
     * GET /api/wallet/{userId}
     */
    @GetMapping("/{userId}")
    public WalletResponseDTO getWallet(@PathVariable Long userId) {
        // Delegate all logic to the Service
        Wallet wallet = walletService.getWalletEntity(userId);
        return new WalletResponseDTO(wallet);
    }

    /**
     * Adds money to the wallet (Top-up).
     * POST /api/wallet/add
     */
    @PostMapping("/add")
    @ResponseStatus(HttpStatus.CREATED)
    public WalletResponseDTO addMoney(@RequestBody WalletRequestDTO request) {
        // Delegate all logic to the Service
        walletService.addMoney(
                request.getUserId(), 
                request.getAmount(), 
                "User initiated top-up"
        );
        
        // Fetch and return the updated wallet state
        Wallet wallet = walletService.getWalletEntity(request.getUserId());
        return new WalletResponseDTO(wallet);
    }
    
    // NOTE: The separate "create" endpoint is no longer strictly necessary 
    // since the service layer handles creation implicitly during any operation.
}

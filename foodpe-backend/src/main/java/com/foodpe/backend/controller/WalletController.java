package com.foodpe.backend.controller;

import com.foodpe.backend.dto.WalletRequestDTO;
import com.foodpe.backend.dto.WalletResponseDTO;
import com.foodpe.backend.model.User;
import com.foodpe.backend.model.Wallet;
import com.foodpe.backend.repository.UserRepository;
import com.foodpe.backend.repository.WalletRepository;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/wallet")
public class WalletController {

    private final WalletRepository walletRepository;
    private final UserRepository userRepository;

    public WalletController(WalletRepository walletRepository, UserRepository userRepository) {
        this.walletRepository = walletRepository;
        this.userRepository = userRepository;
    }

    // ✅ Create wallet for user (first-time)
    @PostMapping("/create/{userId}")
    public WalletResponseDTO createWallet(@PathVariable Long userId) {
        User user = userRepository.findById(userId).orElseThrow();

        // check if already exists
        Wallet wallet = walletRepository.findByUserId(userId)
                .orElse(new Wallet(user, BigDecimal.ZERO));

        wallet.setLastUpdated(LocalDateTime.now());
        walletRepository.save(wallet);

        return new WalletResponseDTO(wallet.getId(), userId, wallet.getBalance(), wallet.getLastUpdated());
    }

    // ✅ Add money
    @PostMapping("/add")
    public WalletResponseDTO addMoney(@RequestBody WalletRequestDTO request) {
        Wallet wallet = walletRepository.findByUserId(request.getUserId())
                .orElseThrow();

        // use add() instead of +
        wallet.setBalance(wallet.getBalance().add(request.getAmount()));
        wallet.setLastUpdated(LocalDateTime.now());
        walletRepository.save(wallet);

        return new WalletResponseDTO(wallet.getId(), request.getUserId(), wallet.getBalance(), wallet.getLastUpdated());
    }

    // ✅ Get wallet balance
    @GetMapping("/{userId}")
    public WalletResponseDTO getWallet(@PathVariable Long userId) {
        Wallet wallet = walletRepository.findByUserId(userId).orElseThrow();

        return new WalletResponseDTO(wallet.getId(), userId, wallet.getBalance(), wallet.getLastUpdated());
    }
}

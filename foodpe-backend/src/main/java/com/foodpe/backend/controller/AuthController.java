package com.foodpe.backend.controller;

import com.foodpe.backend.dto.*;
import com.foodpe.backend.model.User;
import com.foodpe.backend.model.Role;
import com.foodpe.backend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired 
    private UserRepository userRepository;
    
    @Autowired 
    private PasswordEncoder passwordEncoder;

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest req) {
        try {
            System.out.println("Registration attempt for phone: " + req.getPhone());
            
            if (userRepository.existsByPhone(req.getPhone())) {
                return ResponseEntity.badRequest().body(Map.of("error", "Phone already registered"));
            }
            
            Role role = req.getRole() == null ? Role.USER : req.getRole();
            User user = new User(req.getPhone(), req.getEmail(), req.getName(), req.getAddress(),
                    passwordEncoder.encode(req.getPassword()), role);
            
            User savedUser = userRepository.save(user);
            System.out.println("User registered successfully with ID: " + savedUser.getId());
            
            return ResponseEntity.ok(Map.of(
                "message", "User registered successfully", 
                "userId", savedUser.getId(),
                "phone", savedUser.getPhone(),
                "role", savedUser.getRole().name()
            ));
        } catch (Exception e) {
            System.out.println("Registration error: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of("error", "Registration failed: " + e.getMessage()));
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest req) {
        try {
            System.out.println("Login attempt for phone: " + req.getPhone());
            
            // Manual authentication without AuthenticationManager
            Optional<User> userOpt = userRepository.findByPhone(req.getPhone());
            if (userOpt.isEmpty()) {
                System.out.println("User not found: " + req.getPhone());
                return ResponseEntity.status(401).body(Map.of("error", "Invalid credentials"));
            }

            User user = userOpt.get();
            if (!passwordEncoder.matches(req.getPassword(), user.getPassword())) {
                System.out.println("Password mismatch for user: " + req.getPhone());
                return ResponseEntity.status(401).body(Map.of("error", "Invalid credentials"));
            }

            System.out.println("Login successful for user: " + req.getPhone());
            return ResponseEntity.ok(Map.of(
                    "message", "Login successful",
                    "userId", user.getId(),
                    "phone", user.getPhone(),
                    "role", user.getRole().name()
            ));
        } catch (Exception e) {
            System.out.println("Login error: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of("error", "Login failed: " + e.getMessage()));
        }
    }

    @GetMapping("/me")
    public ResponseEntity<?> getCurrentUser(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return ResponseEntity.status(401).body(Map.of("error", "Not authenticated"));
        }
        
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        User user = userRepository.findByPhone(userDetails.getUsername()).orElseThrow();
        return ResponseEntity.ok(Map.of(
                "id", user.getId(),
                "phone", user.getPhone(),
                "email", user.getEmail(),
                "name", user.getName(),
                "role", user.getRole().name()
        ));
    }

    // Test endpoint
    @GetMapping("/test")
    public ResponseEntity<?> test() {
        return ResponseEntity.ok(Map.of("message", "Auth controller is working!", "timestamp", System.currentTimeMillis()));
    }
}
package com.foodpe.backend.controller;

import com.foodpe.backend.model.User;
import com.foodpe.backend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private UserRepository userRepository;

    @PostMapping("/register")
    public String register(@RequestBody User user) {
        // Check duplicate phone or email
        if (userRepository.existsByPhone(user.getPhone())) {
            return "Phone already registered";
        }
        if (userRepository.existsByEmail(user.getEmail())) {
            return "Email already registered";
        }

        userRepository.save(user);
        return "User registered successfully";
    }

    @PostMapping("/login")
    public String login(@RequestBody User loginRequest) {
        Optional<User> userOpt = userRepository.findByPhone(loginRequest.getPhone());

        if (userOpt.isPresent()) {
            User user = userOpt.get();
            if (user.getPassword().equals(loginRequest.getPassword())) {
                return "Login successful";
            } else {
                return "Invalid password";
            }
        } else {
            return "User not found with this phone number";
        }
    }

    // ✅ NEW: fetch all users
    @GetMapping
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    // ✅ NEW: fetch current logged-in user
    @GetMapping("/me")
    public User getMyProfile(Authentication authentication) {
        String phone = authentication.getName(); // comes from JWT
        return userRepository.findByPhone(phone)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }
    // ✅ User can see their own profile
    @GetMapping("/{id}")
    public User getUserById(@PathVariable Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }
}

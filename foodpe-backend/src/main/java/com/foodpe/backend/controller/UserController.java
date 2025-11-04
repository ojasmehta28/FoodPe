package com.foodpe.backend.controller;

import com.foodpe.backend.dto.UpdateLocationRequest;
import com.foodpe.backend.dto.PhoneRequest; 
import com.foodpe.backend.dto.UpdateFCMTokenRequest;
import com.foodpe.backend.model.User;
import com.foodpe.backend.service.UserService;
import com.foodpe.backend.service.UserServiceImpl;

import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*; 

import java.util.List;

import com.foodpe.backend.exception.ResourceNotFoundException; 

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserServiceImpl userService; // Changed to UserServiceImpl

    @Autowired
    public UserController(UserServiceImpl userService) { // Changed parameter type
        this.userService = userService;
    }

    @PostMapping("/register")
    public String register(@RequestBody User user) {
        return userService.registerUser(user);
    }

    @PostMapping("/login")
    public String login(@RequestBody User loginRequest) {
        return userService.loginUser(loginRequest);
    }

    @GetMapping
    public List<User> getAllUsers() {
        return userService.getAllUsers();
    }

    @PostMapping("/me")
    public User getMyProfile(@RequestBody PhoneRequest request) {
        String phone = request.getPhone(); 
        return userService.getMyProfile(phone);
    }
    
    @PutMapping("/{phone}/location")
    public ResponseEntity<User> updateUserLocationByPhone(
            @PathVariable String phone, 
            @RequestBody UpdateLocationRequest locationRequest) {
        
        User updatedUser = userService.updateUserLocation(phone, locationRequest);
        return ResponseEntity.ok(updatedUser);
    }
    
    @GetMapping("/{id}")
    public User getUserById(@PathVariable Long id) {
        return userService.getUserById(id);
    }
    
    @PutMapping("/fcm-token")
    public ResponseEntity<String> updateFCMToken(@Valid @RequestBody UpdateFCMTokenRequest request) {
        userService.updateFCMToken(request.getUserId(), request.getFcmToken()); // Fixed: now uses userService
        return ResponseEntity.ok("FCM token updated successfully");
    }
}
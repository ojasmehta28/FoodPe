package com.foodpe.backend.controller;

import com.foodpe.backend.dto.UpdateLocationRequest;
import com.foodpe.backend.dto.PhoneRequest; // NEW DTO import
import com.foodpe.backend.model.User;
import com.foodpe.backend.service.UserService; 
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*; 
import org.springframework.security.core.Authentication; // Keep import for clarity, but it's unused in /me logic

import java.util.List;

// NOTE: Added dummy ResourceNotFoundException import for compilation, 
// assuming it exists in the codebase for the UserService to use.
import com.foodpe.backend.exception.ResourceNotFoundException; 


@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    // Inject UserService via constructor
    @Autowired
    public UserController(UserService userService) {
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

    // ✅ fetch all users
    @GetMapping
    public List<User> getAllUsers() {
        return userService.getAllUsers();
    }

    /**
     * Retrieves the profile of a user by phone number passed in the request body.
     * WARNING: This bypasses authentication and is highly insecure for production.
     */
    @PostMapping("/me") // Changed to POST to accept PhoneRequest in the body
    public User getMyProfile(@RequestBody PhoneRequest request) {
        String phone = request.getPhone(); 
        // Delegate logic to the service
        return userService.getMyProfile(phone);
    }
    
    /**
     * Updates a user's location using the phone number from the path variable.
     * WARNING: This bypasses authentication and is highly insecure for production.
     * Replaces the old /me/location endpoint.
     */
    @PutMapping("/{phone}/location") // New path with phone in URL
    public ResponseEntity<User> updateUserLocationByPhone(
            @PathVariable String phone, 
            @RequestBody UpdateLocationRequest locationRequest) {
        
        // Delegate logic to the service
        User updatedUser = userService.updateUserLocation(phone, locationRequest);
        
        return ResponseEntity.ok(updatedUser);
    }
    
    // ✅ User can see their own profile
    @GetMapping("/{id}")
    public User getUserById(@PathVariable Long id) {
        return userService.getUserById(id);
    }
    
    // Removed the old getMyProfile and updateUserLocation methods that accepted 'Authentication'
}

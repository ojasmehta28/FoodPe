package com.foodpe.backend.controller;

import com.foodpe.backend.dto.UpdateLocationRequest;
import com.foodpe.backend.model.User;
import com.foodpe.backend.service.UserService; // Import the new service
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import com.foodpe.backend.exception.ResourceNotFoundException;

import java.util.List;
import java.util.Optional;

// NOTE: Added dummy ResourceNotFoundException import for compilation, 
// assuming it exists in the codebase for the UserService to use.
// In a real project, this would be a custom exception class.
import com.foodpe.backend.exception.ResourceNotFoundException; 


@RestController
@RequestMapping("/api/users")
public class UserController {

    // Removed direct UserRepository injection
    private final UserService userService;

    // Inject UserService via constructor
    @Autowired
    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    public String register(@RequestBody User user) {
        // Delegate logic to the service
        return userService.registerUser(user);
    }

    @PostMapping("/login")
    public String login(@RequestBody User loginRequest) {
        // Delegate login logic to the service
        return userService.loginUser(loginRequest);
    }

    // ✅ fetch all users
    @GetMapping
    public List<User> getAllUsers() {
        // Delegate logic to the service
        return userService.getAllUsers();
    }

    // ✅ fetch current logged-in user
    @GetMapping("/me")
    public User getMyProfile(Authentication authentication) {
        String phone = authentication.getName(); // comes from JWT
        // Delegate logic to the service
        return userService.getMyProfile(phone);
    }
    
    // ✅ Update current user's location
    @PutMapping("/me/location")
    public ResponseEntity<User> updateUserLocation(
            Authentication authentication, 
            @RequestBody UpdateLocationRequest locationRequest) {
        
        String phone = authentication.getName();
        // Delegate logic to the service
        User updatedUser = userService.updateUserLocation(phone, locationRequest);
        
        return ResponseEntity.ok(updatedUser);
    }
    
    // ✅ User can see their own profile
    @GetMapping("/{id}")
    public User getUserById(@PathVariable Long id) {
        // Delegate logic to the service
        return userService.getUserById(id);
    }
}

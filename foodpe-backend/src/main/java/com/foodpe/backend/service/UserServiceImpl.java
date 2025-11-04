package com.foodpe.backend.service;

import com.foodpe.backend.dto.UpdateLocationRequest;
import com.foodpe.backend.model.User;
import com.foodpe.backend.repository.UserRepository;
import com.foodpe.backend.exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Handles all business logic related to User entities, including creation,
 * retrieval, and updating profile data like location.
 */
@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    @Autowired
    public UserServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * Finds a user by their phone number. Used primarily for authentication.
     * @param phone The user's phone number.
     * @return Optional containing the User if found.
     */
    public Optional<User> findUserByPhone(String phone) {
        // NOTE: Assuming your User entity uses 'getPhone()' for the phone number
        return userRepository.findByPhone(phone);
    }
    
    /**
     * Registers a new user after checking for duplicates.
     * @param user The User entity to be saved.
     * @return A success message or an error message regarding duplication.
     */
    @Transactional
    public String registerUser(User user) {
        // NOTE: Assuming your User entity uses 'getPhone()' for the phone number
        if (userRepository.existsByPhone(user.getPhone())) {
            return "Phone already registered";
        }
        if (userRepository.existsByEmail(user.getEmail())) {
            return "Email already registered";
        }

        userRepository.save(user);
        return "User registered successfully";
    }

    /**
     * Retrieves the profile of the currently authenticated user by phone.
     * @param phone The phone number from the security context (JWT).
     * @return The User entity.
     * @throws ResourceNotFoundException if the user is not found.
     */
    public User getMyProfile(String phone) {
        return userRepository.findByPhone(phone)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with phone: " + phone));
    }
    
    /**
     * Retrieves a user by their ID.
     * @param id The user's ID.
     * @return The User entity.
     * @throws ResourceNotFoundException if the user is not found.
     */
    public User getUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + id));
    }

    /**
     * Retrieves all users (typically an Admin-only function).
     * @return A list of all User entities.
     */
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }
    
    /**
     * Updates the location (latitude and longitude) for the authenticated user.
     * @param phone The phone number of the authenticated user.
     * @param locationRequest The DTO containing the new coordinates.
     * @return The updated User entity.
     * @throws ResourceNotFoundException if the user is not found.
     */
    @Transactional
    public User updateUserLocation(String phone, UpdateLocationRequest locationRequest) {
        User user = getMyProfile(phone); // Reuses logic to find the user by phone

        user.setLatitude(locationRequest.getLatitude());
        user.setLongitude(locationRequest.getLongitude());
        
        return userRepository.save(user);
    }
    
    /**
     * Handles basic user login validation.
     * Note: Login logic remains simple for now, but a dedicated AuthService is often better.
     * @param loginRequest A temporary User object containing phone and password for login.
     * @return A success or failure message.
     */
    public String loginUser(User loginRequest) {
          Optional<User> userOpt = findUserByPhone(loginRequest.getPhone());

        if (userOpt.isPresent()) {
            User user = userOpt.get();
            // This is a basic password check; in production, use a dedicated PasswordEncoder (e.g., BCrypt)
            if (user.getPassword().equals(loginRequest.getPassword())) {
                return "Login successful";
            } else {
                return "Invalid password";
            }
        } else {
            return "User not found with this phone number";
        }
    }
    /**
     * Updates the FCM token for push notifications for a given user.
     * @param userId The ID of the user.
     * @param fcmToken The new FCM token to be set.
     * @throws ResourceNotFoundException if the user is not found.
     */
    @Transactional
    public void updateFCMToken(Long userId, String fcmToken) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        
        user.setFcmToken(fcmToken);
        userRepository.save(user);
    }
}

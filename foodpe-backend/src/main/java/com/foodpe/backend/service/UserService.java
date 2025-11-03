package com.foodpe.backend.service;

import com.foodpe.backend.dto.UpdateLocationRequest;
import com.foodpe.backend.model.User;
import java.util.List;
import java.util.Optional;

/**
 * Defines the contract for User management operations.
 * (The concrete implementation is often named UserService or UserServiceImpl).
 */
public interface UserService {

    Optional<User> findUserByPhone(String phone);
    
    String registerUser(User user);

    User getMyProfile(String phone);
    
    User getUserById(Long id);

    List<User> getAllUsers();
    
    User updateUserLocation(String phone, UpdateLocationRequest locationRequest);
    
    String loginUser(User loginRequest); 
}

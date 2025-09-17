package com.foodpe.backend.controller;

import com.foodpe.backend.dto.*;
import com.foodpe.backend.model.User;
import com.foodpe.backend.model.Role;
import com.foodpe.backend.repository.UserRepository;
import com.foodpe.backend.security.JwtService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;


@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired private AuthenticationManager authManager;
    @Autowired private UserRepository userRepository;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private JwtService jwtService;

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest req) {
        if (userRepository.existsByPhone(req.getPhone())) {
            return ResponseEntity.badRequest().body(Map.of("error", "Phone already registered"));
        }
        Role role = req.getRole() == null ? Role.USER : req.getRole();
        User user = new User(req.getPhone(), req.getEmail(), req.getName(), req.getAddress(),
                passwordEncoder.encode(req.getPassword()), role);
        userRepository.save(user);
        return ResponseEntity.ok(Map.of("message", "User registered", "userId", user.getId()));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest req) {
        Authentication authentication = authManager.authenticate(
                new UsernamePasswordAuthenticationToken(req.getPhone(), req.getPassword())
        );

        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        User user = userRepository.findByPhone(req.getPhone()).orElseThrow();
        String token = jwtService.generateToken(userDetails, user);

        return ResponseEntity.ok(new LoginResponse(token, user.getId(), user.getPhone(), user.getRole().name()));
    }
    @GetMapping("/me")
public ResponseEntity<?> getCurrentUser(Authentication authentication) {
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

}

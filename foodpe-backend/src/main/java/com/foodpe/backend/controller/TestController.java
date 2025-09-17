package com.foodpe.backend.controller;

import com.foodpe.backend.model.User;
import com.foodpe.backend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/test")
public class TestController {

    @Autowired
    private UserRepository userRepository;

    @PostMapping("/addUser")
    public User addUser(@RequestBody User user) {
        return userRepository.save(user);
    }

    @GetMapping("/hello")
    public String hello() {
        return "Hello from TestController!";
    }
}

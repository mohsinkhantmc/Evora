package com.khan.practice.controller;

import com.khan.practice.model.User;
import com.khan.practice.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private UserRepository userRepository;

    @GetMapping("/users")
    public List<User> getAllUsers() {
        return userRepository.findByUserRole_RoleNameIgnoreCase("user");
    }

    @GetMapping("/venue_owner")
    public List<User> getAllVenueOwner() {
        return userRepository.findByUserRole_RoleNameIgnoreCase("venue_owner");
    }

    @GetMapping("/users/{userId}")
    public ResponseEntity<User> getUserById(@PathVariable Integer userId) {
        return userRepository.findById(userId)
                .filter(user -> user.getUserRole() != null &&
                        "user".equalsIgnoreCase(user.getUserRole().getRoleName()))
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/venue_owner/{venueOwnerId}")
    public User getVenueOwnerById(@PathVariable Integer venueOwnerId) {
        return userRepository.findById(venueOwnerId)
                .filter(user -> user.getUserRole() != null &&
                        "venue_owner".equalsIgnoreCase(user.getUserRole().getRoleName()))
                .orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.NOT_FOUND, "Venue owner not found with ID: " + venueOwnerId)
                );
    }


}

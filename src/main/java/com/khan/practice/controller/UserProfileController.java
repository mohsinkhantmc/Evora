package com.khan.practice.controller;

import com.khan.practice.dto.UpdateProfileRequest;
import com.khan.practice.dto.UserProfileDTO;
import com.khan.practice.model.User;
import com.khan.practice.repository.UserRepository;
import com.khan.practice.security.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/user")
public class UserProfileController {

    @Autowired
    private UserRepository userRepository;

    // Only for authenticated users
    @GetMapping("/profile")
    public ResponseEntity<?> getUserProfile(Authentication authentication) {
        String email = authentication.getName(); // Extracted from JWT

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return ResponseEntity.ok(new UserProfileDTO(user));
    }

    @PutMapping("/profile")
    public ResponseEntity<?> updateUserProfile(
            Authentication authentication,
            @RequestBody UpdateProfileRequest updateRequest) {

        String email = authentication.getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (updateRequest.getName() != null && !updateRequest.getName().isBlank()) {
            user.setName(updateRequest.getName());
        }

        if (updateRequest.getPhone() != null && !updateRequest.getPhone().isBlank()) {
            user.setPhone(updateRequest.getPhone());
        }

        userRepository.save(user);

        // Return message + profile
        Map<String, Object> response = new HashMap<>();
        response.put("message", "User profile updated successfully");
        response.put("profile", new UserProfileDTO(user));

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/profile")
    public ResponseEntity<?> deleteUserProfile(Authentication authentication) {
        String email = authentication.getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        userRepository.delete(user);

        Map<String, Object> response = new HashMap<>();
        response.put("message", "User profile deleted successfully");

        return ResponseEntity.ok(response);
    }
}

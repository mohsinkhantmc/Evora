package com.khan.practice.controller;

import com.khan.practice.dto.LoginRequest;
import com.khan.practice.dto.SignupRequest;
import com.khan.practice.model.User;
import com.khan.practice.repository.UserRepository;
import com.khan.practice.security.JwtUtil;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.crypto.password.PasswordEncoder;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;

import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    // Signup
    @PostMapping("/signup")
    public ResponseEntity<?> signup(@RequestBody SignupRequest request) {
        if (userRepository.findByEmail(request.email).isPresent()) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("Email already in use");
        }

        User user = new User();
        user.setName(request.name);
        user.setEmail(request.email);
        user.setPasswordHash(passwordEncoder.encode(request.password)); // ✅ hash here
        user.setPhone(request.phone);
        user.setUserRole(request.userRole);

        userRepository.save(user);

        return ResponseEntity.status(HttpStatus.CREATED).body("User registered successfully");
    }



    // Login
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request, HttpServletResponse response) {
        return userRepository.findByEmail(request.email)
                .filter(user -> passwordEncoder.matches(request.password, user.getPasswordHash()))
                .map(user -> {
                    String token = jwtUtil.generateToken(user.getEmail(), String.valueOf(user.getUserRole().getRoleName()));

                    // 1. Create HTTP-only cookie
                    Cookie cookie = new Cookie("token", token);
                    cookie.setHttpOnly(true);
                    cookie.setSecure(true); // only for HTTPS; set to false for local dev if needed
                    cookie.setPath("/");
                    cookie.setMaxAge(24 * 60 * 60); // 1 day

                    // 2. Add cookie to response
                    response.addCookie(cookie);

                    System.out.println(user.getUserRole().getRoleName());
                    // 3 send response
                    return ResponseEntity.ok().body(
                            Map.of(
                                    "token", token,
                                    "name", user.getName(),
                                    "role", user.getUserRole().getRoleName()
                            )
                    );

                })
                .orElse(ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("message", "Username or password incorrect")));
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpServletResponse response) {
        Cookie cookie = new Cookie("token", null);
        cookie.setPath("/");
        cookie.setMaxAge(0);
        response.addCookie(cookie);
        return ResponseEntity.ok(Map.of("message", "Logged out"));
    }

}

package com.khan.practice.controller;

import com.khan.practice.model.Cart;
import com.khan.practice.model.CartSlot;
import com.khan.practice.model.User;
import com.khan.practice.repository.CartRepository;
import com.khan.practice.repository.CartSlotRepository;
import com.khan.practice.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class CartController {

    @Autowired
    CartRepository cartRepository;

    @Autowired
    UserRepository userRepository;

    @Autowired
    CartSlotRepository cartSlotRepository;

    @GetMapping("/user/cart")
    public ResponseEntity<?> getUserCart(Authentication authentication) {
        String email = authentication.getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found."));

        Cart cart = cartRepository.findByUser_UserID(user.getUserID())
                .orElseThrow(() -> new RuntimeException("Cart not found."));

        List<CartSlot> cartSlots = cartSlotRepository.findByCart(cart);

        return ResponseEntity.ok(cartSlots);
    }

}

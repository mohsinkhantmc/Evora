package com.khan.practice.controller;


import com.khan.practice.dto.CheckoutRequest;
import com.khan.practice.model.*;
import com.khan.practice.model.User;
import com.khan.practice.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@RestController
public class CheckoutController {

    @Autowired
    private CartRepository cartRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CheckoutRepository checkoutRepository;

    @Autowired
    private CartSlotRepository cartSlotRepository;

    @Autowired
    private BookingSlotRepository bookingSlotRepository;

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private PaymentRepository paymentRepository;

    @PostMapping("/user/checkout")
    public ResponseEntity<?> checkout(@RequestBody CheckoutRequest request, Authentication authentication) {
        // 1. Get user by email from authentication
        String email = authentication.getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found with email: " + email));

        // 2. Fetch user's cart
        Cart cart = cartRepository.findByUser_UserID(user.getUserID())
                .orElseThrow(() -> new RuntimeException("Cart not found for user"));

        // 3. Fetch all CartSlots
        List<CartSlot> cartSlots = cartSlotRepository.findByCart_CartID(cart.getCartID());
        if (cartSlots.isEmpty()) {
            return ResponseEntity.badRequest().body("Cart is empty.");
        }

        // 4. Check if any slot is already booked
        for (CartSlot cs : cartSlots) {
            boolean isBooked = bookingSlotRepository.existsBySlot_SlotID(cs.getSlot().getSlotID());
            if (isBooked) {
                return ResponseEntity.badRequest().body("Slot already booked: SlotID " + cs.getSlot().getSlotID());
            }
        }

        // 5. Create Booking entry
        Booking booking = new Booking();
        booking.setUser(user);
        booking.setStatus("confirmed");
        booking.setBookingDate(LocalDateTime.now());
        booking = bookingRepository.save(booking);

        // Initialize totalAmount as BigDecimal
        BigDecimal totalAmount = BigDecimal.ZERO;

        // 6. Add each CartSlot to BookingSlot
        for (CartSlot cs : cartSlots) {
            BookingSlot bs = new BookingSlot();
            bs.setBooking(booking);
            bs.setSlot(cs.getSlot());
            bs.setPriceAtBooking(cs.getSlot().getPrice());
            bs.setStatus("BOOKED");

            bookingSlotRepository.save(bs);

            // Add to totalAmount using BigDecimal
            totalAmount = totalAmount.add(cs.getSlot().getPrice());
        }

        // 7. Create Checkout record
        Checkout checkout = new Checkout();
        checkout.setUser(user);
        checkout.setTotalAmount(totalAmount);
        checkout.setPaymentMethod(request.getPaymentMethod());
        checkout.setStatus("PENDING"); // or "COMPLETED" based on payment status
        checkout.setCreatedAt(LocalDateTime.now());
        checkoutRepository.save(checkout);

        // 8. Create Payment record (if payment method is CARD)
        if (request.getPaymentMethod().equalsIgnoreCase("CARD")) {
            Payment payment = new Payment();
            payment.setBooking(booking);
            payment.setAmount(totalAmount);
            payment.setPaymentMethod("CARD");
            payment.setStatus("PAID"); // Simulated status (assume successful)
            payment.setPaidAt(LocalDateTime.now());
            paymentRepository.save(payment);
        }

        // 9. Clear the user's cart
//        cartSlotRepository.deleteAll(cartSlots);

        return ResponseEntity.ok("Checkout successful. Booking ID: " + booking.getBookingID());
    }
}

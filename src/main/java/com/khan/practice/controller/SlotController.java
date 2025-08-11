package com.khan.practice.controller;

import com.khan.practice.dto.CreateSlotRequest;
import com.khan.practice.model.*;
import com.khan.practice.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;

@RestController
public class SlotController {

    @Autowired
    private SlotRepository slotRepository;

    @Autowired
    private VenueRepository venueRepository;

    @Autowired
    private VenueSportRepository venueSportRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    BookingRepository bookingRepository;

    @Autowired
    BookingSlotRepository bookingSlotRepository;

    @Autowired
    CartSlotRepository cartSlotRepository;

    @Autowired
    CartRepository cartRepository;



    @PostMapping("/venue-owner/add-slots")
    public ResponseEntity<?> addSlot(@RequestBody CreateSlotRequest request, Authentication authentication) {
        String email = authentication.getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found with email: " + email));

        Optional<VenueSport> optionalVenue = venueSportRepository.findById(request.getVenueSportID());
        if (optionalVenue.isEmpty()) {
            return ResponseEntity.badRequest().body("VenueSport not found with ID: " + request.getVenueSportID());
        }

        VenueSport venueSport = optionalVenue.get();
        Venue venue = venueSport.getVenue();

        if (!venue.getCreatedBy().getUserID().equals(user.getUserID())) {
            return ResponseEntity.status(403).body("You do not have permission to add slots to this venue.");
        }

        LocalDateTime start = request.getStartTime();
        LocalDateTime end = request.getEndTime();

        int addedCount = 0;
        List<Slot> overlappingSlots = new ArrayList<>();

        while (!start.plusHours(1).isAfter(end)) {
            LocalDateTime slotStart = start;
            LocalDateTime slotEnd = start.plusHours(1);

            List<Slot> foundOverlapping = slotRepository.findOverlappingSlots(venueSport, request.getSlotDate(), slotStart, slotEnd);

            if (foundOverlapping.isEmpty()) {
                Slot slot = new Slot();
                slot.setVenueSport(venueSport);
                slot.setSlotDate(request.getSlotDate());
                slot.setStartTime(slotStart);
                slot.setEndTime(slotEnd);
                slot.setPrice(request.getPrice());

                slotRepository.save(slot);
                addedCount++;
            } else {
                overlappingSlots.addAll(foundOverlapping);
            }

            start = start.plusHours(1);
        }

        // Prepare response
        Map<String, Object> response = new HashMap<>();
        response.put("message", addedCount + " slot(s) added successfully.");
        response.put("overlappingSlotsCount", overlappingSlots.size());
        response.put("overlappingSlots", overlappingSlots);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/user/slots/by-venue/{venueId}")
    public ResponseEntity<?> getSlotsByVenue(@PathVariable Integer venueId) {
        Optional<Venue> venueOpt = venueRepository.findById(venueId);

        if (venueOpt.isEmpty()) {
            return ResponseEntity.badRequest().body("Venue not found with ID: " + venueId);
        }

        List<Slot> slots = slotRepository.findAllByVenueSport_Venue_VenueID(venueId);

        if (slots.isEmpty()) {
            return ResponseEntity.ok("No slots found for this venue.");
        }

        return ResponseEntity.ok(slots);
    }

    @PostMapping("/user/slots/book/{slotId}")
    public ResponseEntity<?> addToCart(@PathVariable Integer slotId, Authentication authentication) {
        String email = authentication.getName();

        // 1. Fetch user
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found."));

        // 2. Fetch the slot
        Slot slot = slotRepository.findById(slotId)
                .orElseThrow(() -> new RuntimeException("Slot not found."));

        // 3. Check if slot is already booked via BookingSlot table
        boolean isSlotBooked = bookingSlotRepository.existsBySlot(slot);
        if (isSlotBooked) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("Slot is already booked.");
        }

        // 4. Check if slot is already in any cart (any user's cart)
        boolean isSlotInAnyCart = cartSlotRepository.existsBySlot(slot);
        if (isSlotInAnyCart) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("Slot is already added to another cart.");
        }

        // 5. Get or create a cart for the user
        Cart cart = cartRepository.findByUser_UserID(user.getUserID())
                .orElseGet(() -> {
                    Cart newCart = new Cart();
                    newCart.setUser(user);
                    newCart.setCreatedAt(LocalDateTime.now());
                    return cartRepository.save(newCart);
                });

        // 6. Add slot to the user's cart
        CartSlot cartSlot = new CartSlot();
        cartSlot.setCart(cart);
        cartSlot.setSlot(slot);
        cartSlot.setAddedAt(LocalDateTime.now());

        cartSlotRepository.save(cartSlot);

        return ResponseEntity.ok("Slot added to cart successfully.");
    }


    @GetMapping("/user/my-bookings")
    public ResponseEntity<?> getMyBookings(Authentication authentication) {
        String email = authentication.getName();

        Optional<User> userOpt = userRepository.findByEmail(email);
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("User not found.");
        }

        User user = userOpt.get();

        List<Booking> bookings = bookingRepository.findByUser_UserID(user.getUserID());

        if (bookings.isEmpty()) {
            return ResponseEntity.ok("You have no bookings yet.");
        }

        return ResponseEntity.ok(bookings);
    }

    @GetMapping("/venue-owner/my-bookings")
    public ResponseEntity<?> getVenueOwnerBookings(Authentication authentication) {
        String email = authentication.getName();

        Optional<User> ownerOpt = userRepository.findByEmail(email);
        if (ownerOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Venue owner not found.");
        }

        User owner = ownerOpt.get();

        List<Booking> bookings = bookingRepository.findAllBookingsForVenueOwner(owner.getUserID());

        if (bookings.isEmpty()) {
            return ResponseEntity.ok("No bookings for your venues.");
        }

        return ResponseEntity.ok(bookings);
    }


}

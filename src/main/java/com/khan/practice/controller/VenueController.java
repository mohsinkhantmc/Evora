package com.khan.practice.controller;

import com.khan.practice.dto.AddSportsToVenueRequest;
import com.khan.practice.dto.AddVenueRequest;
import com.khan.practice.model.Sport;
import com.khan.practice.model.User;
import com.khan.practice.model.Venue;
import com.khan.practice.model.VenueSport;
import com.khan.practice.repository.SportRepository;
import com.khan.practice.repository.UserRepository;
import com.khan.practice.repository.VenueRepository;
import com.khan.practice.repository.VenueSportRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
public class VenueController {

    @Autowired
    private VenueRepository venueRepository;

    @Autowired
    private VenueSportRepository venueSportRepository;

    @Autowired
    private SportRepository sportRepository;

    @Autowired
    private UserRepository userRepository;

    @GetMapping("/user/venues")
    public ResponseEntity<List<Venue>> getAllVenues() {
        List<Venue> venues = venueRepository.findByIsVerifiedTrue();
        return ResponseEntity.ok(venues);
    }

    // ✅ Add venue (only for venue_owner)
    @PostMapping("/venue_owner/add-venue")
    public ResponseEntity<?> addVenue(@RequestBody AddVenueRequest request, Authentication authentication) {
        // Step 1: Get email from logged-in user
        String email = authentication.getName();

        // Step 2: Get user from DB using email
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found with email: " + email));

        // 🔒 Check for existing venue name (case-insensitive)
        if (venueRepository.existsByVenueNameIgnoreCase(request.getVenueName())) {
            return ResponseEntity.badRequest().body("Venue with this name already exists.");
        }

        // Step 3: Create venue object and set details
        Venue venue = new Venue();
        venue.setVenueName(request.getVenueName());
        venue.setAddress(request.getAddress());
        venue.setCity(request.getCity());
        venue.setContactNumber(request.getContactNumber());
        venue.setImageURL(request.getImageURL());
        venue.setCreatedBy(user);  // ← 🔥 Authenticated user is set here
        venue.setVerified(false); // default

        venueRepository.save(venue);
        return ResponseEntity.ok("Venue added successfully.");
    }

    @PostMapping("/venue-owner/{venueId}/sports")
    public ResponseEntity<String> addSportsToVenue(@PathVariable Integer venueId,
                                                   @RequestBody AddSportsToVenueRequest request) {
        // Step 1: Fetch venue
        Venue venue = venueRepository.findById(venueId)
                .orElseThrow(() -> new RuntimeException("Venue not found"));

        // Step 2: Process each sport
        List<VenueSport> newVenueSports = new ArrayList<>();
        for (Integer sportId : request.getSportIds()) {
            Sport sport = sportRepository.findById(sportId)
                    .orElseThrow(() -> new RuntimeException("Sport not found with ID: " + sportId));

            // 🔒 Check if sport is already added to this venue
            if (!venueSportRepository.existsByVenueAndSport(venue, sport)) {
                VenueSport venueSport = new VenueSport();
                venueSport.setVenue(venue);
                venueSport.setSport(sport);
                newVenueSports.add(venueSport);
            }
        }

        // Step 3: Save only new entries
        venueSportRepository.saveAll(newVenueSports);

        return ResponseEntity.ok("Sports added to venue successfully");
    }



    // ✅ Get venues added by the logged-in venue owner
    @GetMapping("/venue-owner/my-venues")
    public ResponseEntity<List<Venue>> getMyVenues(Authentication authentication) {
        String email = authentication.getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found with email: " + email));

        List<Venue> myVenues = venueRepository.findByCreatedBy(user);

        return ResponseEntity.ok(myVenues);
    }

}

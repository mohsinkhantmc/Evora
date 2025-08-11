package com.khan.practice.repository;

import com.khan.practice.model.User;
import com.khan.practice.model.Venue;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface VenueRepository extends JpaRepository<Venue, Integer> {
    List<Venue> findByIsVerifiedTrue();
    boolean existsByVenueNameIgnoreCase(String venueName);
    List<Venue>  findByCreatedBy(User user);
}

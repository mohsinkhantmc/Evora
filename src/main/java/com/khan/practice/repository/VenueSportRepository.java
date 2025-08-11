package com.khan.practice.repository;

import com.khan.practice.model.VenueSport;
import com.khan.practice.model.Venue;
import com.khan.practice.model.Sport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface VenueSportRepository extends JpaRepository<VenueSport, Integer> {

    boolean existsByVenueAndSport(Venue venue, Sport sport);

    List<VenueSport> findByVenue(Venue venue);

    void deleteByVenueAndSport(Venue venue, Sport sport);
}

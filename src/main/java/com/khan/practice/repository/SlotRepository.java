package com.khan.practice.repository;

import com.khan.practice.model.Slot;
import com.khan.practice.model.VenueSport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;


import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public interface SlotRepository extends JpaRepository<Slot, Integer> {

    @Query("SELECT s FROM Slot s WHERE " +
            "s.venueSport.venue = :venue AND s.slotDate = :slotDate AND " +
            "s.startTime < :endTime AND s.endTime > :startTime")
    List<Slot> findOverlappingSlots(
            @Param("venueSport") VenueSport venueSport,
            @Param("slotDate") LocalDate slotDate,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime
    );

    List<Slot> findAllByVenueSport_Venue_VenueID(Integer venueId);
}

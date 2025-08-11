package com.khan.practice.repository;

import com.khan.practice.model.Booking;
import com.khan.practice.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Integer> {

    // Optional: Fetch all bookings by a specific user
    List<Booking> findByUser(User user);

    List<Booking> findByUser_UserID(Integer userID);

    @Query("SELECT b.booking FROM BookingSlot b WHERE b.slot.venueSport.venue.createdBy.userID = :ownerId")
    List<Booking> findAllBookingsForVenueOwner(@Param("ownerId") Integer ownerId);

}

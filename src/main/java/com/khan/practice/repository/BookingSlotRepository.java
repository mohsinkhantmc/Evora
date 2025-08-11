package com.khan.practice.repository;

import com.khan.practice.model.BookingSlot;
import com.khan.practice.model.Slot;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BookingSlotRepository extends JpaRepository<BookingSlot,Integer> {
    boolean existsBySlot(Slot slot);

    // Optional: Check if a booking exists for a given Slot ID
    boolean existsBySlot_SlotID(Integer slotID);
}

package com.khan.practice.repository;

import com.khan.practice.model.Cart;
import com.khan.practice.model.CartSlot;
import com.khan.practice.model.Slot;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CartSlotRepository extends JpaRepository<CartSlot,Integer> {
    boolean existsBySlot(Slot slot);

    List<CartSlot> findByCart(Cart cart);

    List<CartSlot> findByCart_CartID(Integer cartID);
//    void deleteAll(List<CartSlot> cartSlots);
}

package com.khan.practice.repository;

import com.khan.practice.model.Checkout;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CheckoutRepository extends JpaRepository<Checkout,Integer> {
}

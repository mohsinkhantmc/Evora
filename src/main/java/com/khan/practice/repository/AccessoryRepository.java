package com.khan.practice.repository;

import com.khan.practice.model.Accessory;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AccessoryRepository extends JpaRepository<Accessory,Integer> {
}

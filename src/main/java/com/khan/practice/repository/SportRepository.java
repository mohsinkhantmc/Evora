package com.khan.practice.repository;

import com.khan.practice.model.Sport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SportRepository extends JpaRepository<Sport, Integer> {

    Optional<Sport> findBySportName(String sportName);

    boolean existsBySportNameIgnoreCase(String sportName);
}

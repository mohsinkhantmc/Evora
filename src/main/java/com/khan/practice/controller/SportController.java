package com.khan.practice.controller;

import com.khan.practice.dto.AddSportRequest;
import com.khan.practice.model.Sport;
import com.khan.practice.repository.SportRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class SportController {

    @Autowired
    private SportRepository sportRepository;

    @PostMapping("/admin/add-sport")
    public ResponseEntity<String> addSport(@RequestBody AddSportRequest request) {
        if (sportRepository.existsBySportNameIgnoreCase(request.getSportName())) {
            return ResponseEntity.badRequest().body("Sport already exists.");
        }

        Sport sport = new Sport();
        sport.setSportName(request.getSportName());
        sportRepository.save(sport);

        return ResponseEntity.ok("Sport added successfully.");
    }

    @GetMapping("/admin/view-sports")
    public List<Sport> getSports() {
        return sportRepository.findAll();
    }
}

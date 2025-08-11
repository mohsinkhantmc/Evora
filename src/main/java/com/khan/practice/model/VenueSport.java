package com.khan.practice.model;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "VenueSports")
@Getter
@Setter
public class VenueSport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "VenueSportID")
    private Integer venueSportID;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "VenueID", nullable = false)
    @JsonBackReference
    private Venue venue;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "SportID", nullable = false)
    @JsonManagedReference
    private Sport sport;

}

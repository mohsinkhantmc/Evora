package com.khan.practice.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "Bookings")
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "BookingID")
    private Integer bookingID;

    @ManyToOne
    @JoinColumn(name = "UserID")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private User user;

    @Column(name = "Status")
    private String status;

    @Column(name = "BookingDate")
    private LocalDateTime bookingDate;

    @OneToOne
    @JoinColumn(name = "CheckoutID", nullable = true)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private Checkout checkout;
}

package com.khan.practice.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class AddVenueRequest {
    private String venueName;
    private String address;
    private String city;
    private String contactNumber;
    private String imageURL;
    private Integer createdByUserId; // Corresponds to UserID of the creator
    private List<Integer> sportIds;  // List of SportIDs to associate with the venue
}

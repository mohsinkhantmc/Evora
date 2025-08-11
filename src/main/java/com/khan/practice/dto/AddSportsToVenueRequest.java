package com.khan.practice.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class AddSportsToVenueRequest {
    private List<Integer> sportIds;
}

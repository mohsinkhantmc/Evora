package com.khan.practice.dto;

import lombok.Data;

import java.util.List;

@Data
public class CheckoutRequest {
    private Integer userID;
    private String paymentMethod;
}

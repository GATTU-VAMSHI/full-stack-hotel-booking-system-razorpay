package com.vamshi.luxuryhotel.dto;

import lombok.Data;

@Data
public class PaymentRequest {
    private double amount;
    private String currency;
}
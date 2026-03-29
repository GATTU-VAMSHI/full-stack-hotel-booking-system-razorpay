package com.vamshi.luxuryhotel.dto;

import lombok.Data;

@Data
public class BookingWithPaymentRequest {
    // Room details
    private String checkInDate;
    private String checkOutDate;
    private int numOfAdults;
    private int numOfChildren;

    // Razorpay details
    private String razorpayOrderId;
    private String razorpayPaymentId;
    private String razorpaySignature;
}
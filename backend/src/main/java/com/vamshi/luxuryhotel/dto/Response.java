package com.vamshi.luxuryhotel.dto;


import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.util.List;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Response {

    // General Status
    private int statusCode;
    private String message;

    // Authentication Fields
    private String token;
    private String role;
    private String expirationTime;

    // Booking & Payment Specifics
    private String bookingConfirmationCode;
    private String razorpayOrderId;   // Essential for frontend to open Razorpay modal
    private String paymentId;         // To store/return the verified payment ID
    private String signature;         // To return the verification signature if needed

    // Single Data Objects
    private UserDTO user;
    private RoomDTO room;
    private BookingDTO booking;

    // List Collections
    private List<UserDTO> userList;
    private List<RoomDTO> roomList;
    private List<BookingDTO> bookingList;

    /**
     * Optional: Helper method for error responses
     */
    public static Response error(int code, String message) {
        Response response = new Response();
        response.setStatusCode(code);
        response.setMessage(message);
        return response;
    }

}
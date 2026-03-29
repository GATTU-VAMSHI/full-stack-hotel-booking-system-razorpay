package com.vamshi.luxuryhotel.controller;

import com.vamshi.luxuryhotel.dto.Response;
import com.vamshi.luxuryhotel.service.PaymentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/payments")
public class PaymentController {

    @Autowired
    private PaymentService paymentService;

    /**
     * React calls this first to get the Order ID from Razorpay.
     */
    @PostMapping("/create-order")
    @PreAuthorize("hasAuthority('ADMIN') or hasAuthority('USER')")
    public ResponseEntity<Response> createOrder(@RequestParam("amount") double amount) {
        Response response = paymentService.createOrder(amount);
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }
}

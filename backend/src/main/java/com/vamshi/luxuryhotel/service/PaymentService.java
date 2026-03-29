package com.vamshi.luxuryhotel.service;

import com.vamshi.luxuryhotel.dto.Response;
import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import lombok.RequiredArgsConstructor;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.Formatter;

@Service
@RequiredArgsConstructor
public class PaymentService {

    @Value("${razorpay.key.id}")
    private String razorpayKeyId;
    @Value("${razorpay.key.secret}")
    private String razorpayKeySecret;

    // STEP 1: Create the Order for the frontend popup
    public Response createOrder(double amount) {
        Response response = new Response();
        try {
            RazorpayClient client = new RazorpayClient(razorpayKeyId, razorpayKeySecret);

            JSONObject orderRequest = new JSONObject();
            orderRequest.put("amount", (int) (amount * 100)); // Amount in paise
            orderRequest.put("currency", "INR");
            orderRequest.put("receipt", "hotel_bk_" + System.currentTimeMillis());

            Order order = client.orders.create(orderRequest);

            response.setStatusCode(200);
            response.setRazorpayOrderId(order.get("id")); // Add this field to your Response DTO
            response.setMessage("Order created successfully");
        } catch (Exception e) {
            response.setStatusCode(500);
            response.setMessage("Razorpay Error: " + e.getMessage());
        }
        return response;
    }

    // STEP 2: Verify the signature sent by the frontend
    public boolean verifySignature(String orderId, String paymentId, String signature) {
        try {
            String generatedSignature = generateHmacSha256Signature(
                    orderId + "|" + paymentId,
                    razorpayKeySecret
            );
            return generatedSignature.equals(signature);
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Generate HMAC SHA256 signature for payment verification
     */
    private String generateHmacSha256Signature(String data, String secret)
            throws NoSuchAlgorithmException, InvalidKeyException {
        SecretKeySpec secretKey = new SecretKeySpec(secret.getBytes(), "HmacSHA256");
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(secretKey);

        byte[] hmacData = mac.doFinal(data.getBytes());

        return toHexString(hmacData);
    }

    private String toHexString(byte[] bytes) {
        Formatter formatter = new Formatter();
        for (byte b : bytes) {
            formatter.format("%02x", b);
        }
        String result = formatter.toString();
        formatter.close();
        return result;
    }
}




package com.ecommerce.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * RazorpayOrderRequest — payload for POST /api/payment/razorpay/create-order
 * Frontend sends this to get a Razorpay order ID before opening the checkout modal.
 */
@Data
public class RazorpayOrderRequest {

    @NotNull(message = "userId is required")
    private Long userId;

    /** Amount in paise (₹1 = 100 paise) — calculated on backend for security */
    private Long amount;

    /** Order currency — default INR */
    private String currency = "INR";
}

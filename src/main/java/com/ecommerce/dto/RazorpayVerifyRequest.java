package com.ecommerce.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * RazorpayVerifyRequest — payload for POST /api/payment/razorpay/verify
 *
 * After Razorpay checkout success, the frontend receives these three IDs.
 * We verify the signature server-side to confirm payment is genuine.
 */
@Data
public class RazorpayVerifyRequest {

    /** Razorpay order ID (rzp_order_...) created on our backend */
    @NotBlank
    private String razorpayOrderId;

    /** Razorpay payment ID (pay_...) returned after successful payment */
    @NotBlank
    private String razorpayPaymentId;

    /** HMAC-SHA256 signature for verification */
    @NotBlank
    private String razorpaySignature;

    /** Our internal order request — used to place the order after verification */
    @NotNull
    private OrderRequest orderRequest;
}

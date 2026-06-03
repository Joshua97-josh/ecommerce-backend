package com.ecommerce.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * OrderRequest — payload for POST /api/orders
 * Sent by frontend when user clicks "Place Order"
 */
@Data
public class OrderRequest {

    @NotNull(message = "userId is required")
    private Long userId;

    // ── Shipping address fields ───────────────────────────
    @NotBlank(message = "Full name is required")
    private String fullName;

    @NotBlank(message = "Phone number is required")
    private String phone;

    @NotBlank(message = "Address line is required")
    private String addressLine;

    @NotBlank(message = "City is required")
    private String city;

    @NotBlank(message = "State is required")
    private String state;

    @NotBlank(message = "Pincode is required")
    private String pincode;

    /** Payment method chosen: COD | RAZORPAY | STRIPE */
    @NotBlank(message = "Payment method is required")
    private String paymentMethod;

    /** Optional Razorpay/Stripe payment ID after successful payment */
    private String paymentId;
}

package com.ecommerce.controller;

import com.ecommerce.dto.OrderResponse;
import com.ecommerce.dto.RazorpayOrderRequest;
import com.ecommerce.dto.RazorpayVerifyRequest;
import com.ecommerce.service.OrderService;
import com.ecommerce.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * PaymentController — Handles Razorpay payment flow.
 *
 * POST /api/payment/razorpay/create-order  → step 1: get Razorpay order ID
 * POST /api/payment/razorpay/verify        → step 2: verify + place order
 * POST /api/payment/cod                    → COD: skip gateway, place directly
 */
@Slf4j
@RestController
@RequestMapping("/api/payment")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;
    private final OrderService   orderService;

    // ── Step 1: Create Razorpay Order ────────────────────────────────────

    /**
     * Called BEFORE opening the Razorpay modal.
     * Returns a Razorpay order ID which is used to initialise the modal.
     *
     * Request body: { userId, amount (optional — backend calculates), currency }
     * Response:     { id, amount, currency, keyId }
     */
    @PostMapping("/razorpay/create-order")
    public ResponseEntity<?> createRazorpayOrder(
            @Valid @RequestBody RazorpayOrderRequest request) {
        try {
            // Amount in paise (multiply INR by 100)
            long amountInPaise = request.getAmount() != null
                    ? request.getAmount() * 100
                    : 100L;   // fallback — frontend should always send amount

            String receiptId = "receipt_user_" + request.getUserId()
                             + "_" + System.currentTimeMillis();

            Map<String, Object> orderData = paymentService.createRazorpayOrder(
                    amountInPaise,
                    request.getCurrency(),
                    receiptId
            );
            return ResponseEntity.ok(orderData);

        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(Map.of("message", e.getMessage()));
        }
    }

    // ── Step 2: Verify Payment + Place Order ──────────────────────────────

    /**
     * Called AFTER Razorpay modal closes with a successful payment.
     *
     * 1. Verifies the HMAC signature
     * 2. If valid → places the order in our DB with paymentId
     * 3. Returns the created OrderResponse
     */
    @PostMapping("/razorpay/verify")
    public ResponseEntity<?> verifyAndPlaceOrder(
            @Valid @RequestBody RazorpayVerifyRequest request) {
        try {
            // ── Verify signature ──────────────────────────────────────────
            boolean valid = paymentService.verifyPaymentSignature(
                    request.getRazorpayOrderId(),
                    request.getRazorpayPaymentId(),
                    request.getRazorpaySignature()
            );

            if (!valid) {
                log.warn("Invalid payment signature for order: {}", request.getRazorpayOrderId());
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(Map.of("message", "Payment verification failed. Please contact support."));
            }

            // ── Place the order ───────────────────────────────────────────
            request.getOrderRequest().setPaymentMethod("RAZORPAY");
            request.getOrderRequest().setPaymentId(request.getRazorpayPaymentId());

            OrderResponse orderResponse = orderService.placeOrder(request.getOrderRequest());

            return ResponseEntity.status(HttpStatus.CREATED).body(orderResponse);

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", e.getMessage()));
        }
    }

    // ── COD: Place Order Directly ─────────────────────────────────────────

    /**
     * Cash on Delivery — no gateway needed.
     * Directly places the order.
     */
    @PostMapping("/cod")
    public ResponseEntity<?> placeCodeOrder(
            @Valid @RequestBody com.ecommerce.dto.OrderRequest request) {
        try {
            request.setPaymentMethod("COD");
            OrderResponse response = orderService.placeOrder(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", e.getMessage()));
        }
    }
}

package com.ecommerce.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Order — JPA entity mapped to the `orders` table.
 * Extended with shipping address and payment fields.
 */
@Entity
@Table(name = "orders")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false)
    private Double total;

    /** PENDING → CONFIRMED → SHIPPED → DELIVERED | CANCELLED */
    @Column(nullable = false, length = 50)
    private String status = "PENDING";

    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    // ── Payment ───────────────────────────────────────────────
    @Column(length = 50)
    private String paymentMethod;   // COD | RAZORPAY | STRIPE

    @Column(length = 255)
    private String paymentId;       // gateway transaction ID

    // ── Shipping address snapshot ─────────────────────────────
    // Stored on the order so future address changes don't affect history
    @Column(length = 150)
    private String fullName;

    @Column(length = 20)
    private String phone;

    @Column(length = 300)
    private String addressLine;

    @Column(length = 100)
    private String city;

    @Column(length = 100)
    private String state;

    @Column(length = 10)
    private String pincode;

    // ── Items ─────────────────────────────────────────────────
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderItem> items = new ArrayList<>();
}

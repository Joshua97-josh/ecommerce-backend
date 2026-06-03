package com.ecommerce.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * OrderItem — JPA entity mapped to the `order_items` table.
 *
 * Represents one product line within an Order.
 * Price is captured at the time of purchase (snapshot),
 * so future product price changes won't affect past orders.
 */
@Entity
@Table(name = "order_items")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** The parent Order this item belongs to */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    /** The product that was ordered */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id")
    private Product product;

    /** Number of units ordered */
    @Column(nullable = false)
    private Integer quantity;

    /**
     * Price per unit at the time of purchase.
     * Stored separately so price changes don't affect order history.
     */
    @Column(nullable = false)
    private Double price;
}

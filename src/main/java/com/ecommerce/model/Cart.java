package com.ecommerce.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Cart — JPA entity mapped to the `cart` table.
 *
 * Each row represents one product in a user's active cart.
 * Multiple rows per user are allowed (one per distinct product).
 */
@Entity
@Table(name = "cart")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Cart {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Many-to-One: many cart entries belong to one User.
     * FetchType.LAZY → User is not loaded unless accessed.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    /**
     * Many-to-One: many cart entries can reference one Product.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    /** How many units of this product the user has added */
    @Column(nullable = false)
    private Integer quantity = 1;
}

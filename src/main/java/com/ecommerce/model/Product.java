package com.ecommerce.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Product — JPA entity mapped to the `products` table.
 */
@Entity
@Table(name = "products")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Short product title shown on listing cards */
    @Column(nullable = false, length = 255)
    private String title;

    /** Full product description for the detail page */
    @Column(columnDefinition = "TEXT")
    private String description;

    /** Sale price in INR (or your base currency) */
    @Column(nullable = false)
    private Double price;

    /** Current inventory count — orders reduce this */
    @Column(nullable = false)
    private Integer stock = 0;

    /** Full URL to the product image (CDN / Unsplash / S3) */
    @Column(columnDefinition = "TEXT")
    private String imageUrl;

    /** Category label used for filtering (e.g. Electronics, Clothing) */
    @Column(length = 100)
    private String category;
}

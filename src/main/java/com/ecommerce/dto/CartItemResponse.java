package com.ecommerce.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * CartItemResponse — clean DTO sent to the frontend.
 * Avoids lazy-loading issues by flattening nested entities.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CartItemResponse {
    private Long   cartId;
    private Long   productId;
    private String title;
    private String imageUrl;
    private Double price;
    private int    quantity;
    private int    stock;
    private Double subtotal;   // price × quantity
}

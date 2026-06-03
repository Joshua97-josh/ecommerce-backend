package com.ecommerce.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * OrderResponse — clean DTO returned to frontend after order placement
 * or when listing order history.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderResponse {

    private Long              orderId;
    private String            status;
    private Double            total;
    private LocalDateTime     createdAt;
    private String            paymentMethod;

    // Shipping info snapshot
    private String fullName;
    private String phone;
    private String addressLine;
    private String city;
    private String state;
    private String pincode;

    // Line items
    private List<OrderItemDto> items;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class OrderItemDto {
        private Long   productId;
        private String title;
        private String imageUrl;
        private int    quantity;
        private Double price;
        private Double subtotal;
    }
}

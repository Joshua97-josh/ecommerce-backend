package com.ecommerce.controller;

import com.ecommerce.dto.CartItemResponse;
import com.ecommerce.dto.CartRequest;
import com.ecommerce.model.Cart;
import com.ecommerce.service.CartService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * CartController — REST endpoints for the shopping cart.
 *
 * All routes require a valid JWT (configured in SecurityConfig).
 *
 * GET    /api/cart/{userId}          → get user's cart items
 * POST   /api/cart/add               → add item (or increment qty)
 * PUT    /api/cart/update/{cartId}   → update quantity
 * DELETE /api/cart/remove/{cartId}   → remove single item
 * DELETE /api/cart/clear/{userId}    → clear entire cart
 */
@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    /** Get all cart items for a user — returns clean DTO list */
    @GetMapping("/{userId}")
    public ResponseEntity<List<CartItemResponse>> getCart(@PathVariable Long userId) {
        List<Cart> items = cartService.getCartByUserId(userId);
        List<CartItemResponse> response = items.stream().map(this::toDto).toList();
        return ResponseEntity.ok(response);
    }

    /** Add a product to cart */
    @PostMapping("/add")
    public ResponseEntity<?> addToCart(@Valid @RequestBody CartRequest request) {
        try {
            Cart cart = cartService.addToCart(
                    request.getUserId(),
                    request.getProductId(),
                    request.getQuantity()
            );
            return ResponseEntity.status(HttpStatus.CREATED).body(toDto(cart));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    /** Update quantity of a cart item */
    @PutMapping("/update/{cartId}")
    public ResponseEntity<?> updateQuantity(
            @PathVariable Long cartId,
            @RequestBody Map<String, Integer> body) {
        try {
            int qty = body.getOrDefault("quantity", 1);
            Cart cart = cartService.updateQuantity(cartId, qty);
            return ResponseEntity.ok(toDto(cart));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    /** Remove a single item from the cart */
    @DeleteMapping("/remove/{cartId}")
    public ResponseEntity<?> removeItem(@PathVariable Long cartId) {
        try {
            cartService.removeFromCart(cartId);
            return ResponseEntity.ok(Map.of("message", "Item removed from cart"));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", e.getMessage()));
        }
    }

    /** Clear entire cart (used after order placement) */
    @DeleteMapping("/clear/{userId}")
    public ResponseEntity<?> clearCart(@PathVariable Long userId) {
        cartService.clearCart(userId);
        return ResponseEntity.ok(Map.of("message", "Cart cleared"));
    }

    /** Map Cart entity → CartItemResponse DTO */
    private CartItemResponse toDto(Cart cart) {
        double subtotal = cart.getProduct().getPrice() * cart.getQuantity();
        return new CartItemResponse(
                cart.getId(),
                cart.getProduct().getId(),
                cart.getProduct().getTitle(),
                cart.getProduct().getImageUrl(),
                cart.getProduct().getPrice(),
                cart.getQuantity(),
                cart.getProduct().getStock(),
                subtotal
        );
    }
}

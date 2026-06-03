package com.ecommerce.service;

import com.ecommerce.model.Cart;
import com.ecommerce.model.Product;
import com.ecommerce.model.User;
import com.ecommerce.repository.CartRepository;
import com.ecommerce.repository.ProductRepository;
import com.ecommerce.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * CartService — Business logic for cart operations.
 *
 * Rules:
 *   - If product already in cart → increment quantity
 *   - Cannot add more than available stock
 *   - Removing last item deletes the cart row
 */
@Service
@RequiredArgsConstructor
public class CartService {

    private final CartRepository    cartRepository;
    private final UserRepository    userRepository;
    private final ProductRepository productRepository;

    /** Returns all cart items for a user */
    public List<Cart> getCartByUserId(Long userId) {
        User user = getUser(userId);
        return cartRepository.findByUser(user);
    }

    /**
     * Adds a product to cart.
     * If already present, increases quantity by the given amount.
     */
    @Transactional
    public Cart addToCart(Long userId, Long productId, int quantity) {
        User    user    = getUser(userId);
        Product product = getProduct(productId);

        // Guard: don't exceed stock
        if (quantity < 1) throw new RuntimeException("Quantity must be at least 1");
        if (quantity > product.getStock())
            throw new RuntimeException("Only " + product.getStock() + " units available");

        // Check if product already in cart → increment
        Optional<Cart> existing = cartRepository.findByUserAndProduct(user, product);
        if (existing.isPresent()) {
            Cart cart = existing.get();
            int newQty = cart.getQuantity() + quantity;
            if (newQty > product.getStock())
                throw new RuntimeException("Cannot exceed available stock (" + product.getStock() + ")");
            cart.setQuantity(newQty);
            return cartRepository.save(cart);
        }

        // New cart row
        Cart cart = new Cart();
        cart.setUser(user);
        cart.setProduct(product);
        cart.setQuantity(quantity);
        return cartRepository.save(cart);
    }

    /** Updates the quantity of a specific cart item */
    @Transactional
    public Cart updateQuantity(Long cartId, int quantity) {
        Cart cart = cartRepository.findById(cartId)
                .orElseThrow(() -> new RuntimeException("Cart item not found: " + cartId));

        if (quantity < 1) throw new RuntimeException("Quantity must be at least 1");
        if (quantity > cart.getProduct().getStock())
            throw new RuntimeException("Not enough stock available");

        cart.setQuantity(quantity);
        return cartRepository.save(cart);
    }

    /** Removes a specific item from the cart */
    @Transactional
    public void removeFromCart(Long cartId) {
        if (!cartRepository.existsById(cartId))
            throw new RuntimeException("Cart item not found: " + cartId);
        cartRepository.deleteById(cartId);
    }

    /** Clears the entire cart for a user (called after order placement) */
    @Transactional
    public void clearCart(Long userId) {
        User user = getUser(userId);
        cartRepository.deleteByUser(user);
    }

    // ── Helpers ───────────────────────────────────────────────────────────
    private User getUser(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found: " + id));
    }
    private Product getProduct(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found: " + id));
    }
}

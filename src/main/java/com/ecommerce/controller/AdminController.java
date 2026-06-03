package com.ecommerce.controller;

import com.ecommerce.dto.OrderResponse;
import com.ecommerce.model.Product;
import com.ecommerce.model.User;
import com.ecommerce.repository.UserRepository;
import com.ecommerce.service.OrderService;
import com.ecommerce.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * AdminController — ADMIN-only endpoints.
 *
 * All routes protected by @PreAuthorize("hasAuthority('ADMIN')")
 *
 * POST   /api/admin/product          → create product
 * PUT    /api/admin/product/{id}     → update product
 * DELETE /api/admin/product/{id}     → delete product
 * GET    /api/admin/orders           → all orders
 * PUT    /api/admin/orders/{id}/status → update order status
 * GET    /api/admin/users            → all users
 * GET    /api/admin/stats            → dashboard stats
 */
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@PreAuthorize("hasAuthority('ADMIN')")
public class AdminController {

    private final ProductService  productService;
    private final OrderService    orderService;
    private final UserRepository  userRepository;

    // ── Product Management ────────────────────────────────────────────────

    @PostMapping("/product")
    public ResponseEntity<?> createProduct(@RequestBody Product product) {
        try {
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(productService.createProduct(product));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @PutMapping("/product/{id}")
    public ResponseEntity<?> updateProduct(@PathVariable Long id,
                                           @RequestBody Product product) {
        try {
            return ResponseEntity.ok(productService.updateProduct(id, product));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", e.getMessage()));
        }
    }

    @DeleteMapping("/product/{id}")
    public ResponseEntity<?> deleteProduct(@PathVariable Long id) {
        try {
            productService.deleteProduct(id);
            return ResponseEntity.ok(Map.of("message", "Product deleted"));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", e.getMessage()));
        }
    }

    // ── Order Management ──────────────────────────────────────────────────

    @GetMapping("/orders")
    public ResponseEntity<List<OrderResponse>> getAllOrders() {
        return ResponseEntity.ok(orderService.getAllOrders());
    }

    /**
     * Update order status — e.g. CONFIRMED → SHIPPED → DELIVERED
     * Body: { "status": "SHIPPED" }
     */
    @PutMapping("/orders/{id}/status")
    public ResponseEntity<?> updateOrderStatus(@PathVariable Long id,
                                               @RequestBody Map<String, String> body) {
        try {
            String newStatus = body.get("status");
            if (newStatus == null || newStatus.isBlank())
                return ResponseEntity.badRequest().body(Map.of("message", "status is required"));
            OrderResponse updated = orderService.updateOrderStatus(id, newStatus);
            return ResponseEntity.ok(updated);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    // ── User Management ───────────────────────────────────────────────────

    @GetMapping("/users")
    public ResponseEntity<List<User>> getAllUsers() {
        return ResponseEntity.ok(userRepository.findAll());
    }

    // ── Dashboard Stats ───────────────────────────────────────────────────

    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getStats() {
        long   totalUsers    = userRepository.count();
        long   totalProducts = productService.countProducts();
        long   totalOrders   = orderService.countOrders();
        double totalRevenue  = orderService.getTotalRevenue();

        return ResponseEntity.ok(Map.of(
            "totalUsers",    totalUsers,
            "totalProducts", totalProducts,
            "totalOrders",   totalOrders,
            "totalRevenue",  totalRevenue
        ));
    }
}

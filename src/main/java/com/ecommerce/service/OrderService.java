package com.ecommerce.service;

import com.ecommerce.dto.OrderRequest;
import com.ecommerce.dto.OrderResponse;
import com.ecommerce.model.*;
import com.ecommerce.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository   orderRepository;
    private final UserRepository    userRepository;
    private final CartRepository    cartRepository;
    private final ProductRepository productRepository;

    // ── Place Order ───────────────────────────────────────────────────────
    @Transactional
    public OrderResponse placeOrder(OrderRequest req) {
        User user = userRepository.findById(req.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found"));

        List<Cart> cartItems = cartRepository.findByUser(user);
        if (cartItems.isEmpty())
            throw new RuntimeException("Cart is empty");

        double total = 0;
        for (Cart item : cartItems) {
            Product p = item.getProduct();
            if (item.getQuantity() > p.getStock())
                throw new RuntimeException("Insufficient stock for: " + p.getTitle());
            total += p.getPrice() * item.getQuantity();
        }

        Order order = new Order();
        order.setUser(user);
        order.setTotal(total);
        order.setStatus("CONFIRMED");
        order.setPaymentMethod(req.getPaymentMethod());
        order.setPaymentId(req.getPaymentId());
        order.setFullName(req.getFullName());
        order.setPhone(req.getPhone());
        order.setAddressLine(req.getAddressLine());
        order.setCity(req.getCity());
        order.setState(req.getState());
        order.setPincode(req.getPincode());

        for (Cart item : cartItems) {
            Product p = item.getProduct();
            OrderItem oi = new OrderItem();
            oi.setOrder(order);
            oi.setProduct(p);
            oi.setQuantity(item.getQuantity());
            oi.setPrice(p.getPrice());
            order.getItems().add(oi);
            p.setStock(p.getStock() - item.getQuantity());
            productRepository.save(p);
        }

        Order saved = orderRepository.save(order);
        cartRepository.deleteByUser(user);
        return toResponse(saved);
    }

    // ── Get Orders by User ────────────────────────────────────────────────
    public List<OrderResponse> getOrdersByUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return orderRepository.findByUserOrderByCreatedAtDesc(user)
                .stream().map(this::toResponse).toList();
    }

    // ── Get Single Order ──────────────────────────────────────────────────
    public OrderResponse getOrderById(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found: " + orderId));
        return toResponse(order);
    }

    // ── Cancel Order ──────────────────────────────────────────────────────
    @Transactional
    public OrderResponse cancelOrder(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        if ("DELIVERED".equals(order.getStatus()))
            throw new RuntimeException("Delivered orders cannot be cancelled");
        if ("CANCELLED".equals(order.getStatus()))
            throw new RuntimeException("Order is already cancelled");

        for (OrderItem item : order.getItems()) {
            Product p = item.getProduct();
            if (p != null) { p.setStock(p.getStock() + item.getQuantity()); productRepository.save(p); }
        }
        order.setStatus("CANCELLED");
        return toResponse(orderRepository.save(order));
    }

    // ── All Orders (Admin) ────────────────────────────────────────────────
    public List<OrderResponse> getAllOrders() {
        return orderRepository.findAll().stream().map(this::toResponse).toList();
    }

    // ── Update Order Status (Admin) ───────────────────────────────────────
    @Transactional
    public OrderResponse updateOrderStatus(Long orderId, String status) {
        List<String> valid = List.of("PENDING","CONFIRMED","SHIPPED","DELIVERED","CANCELLED");
        if (!valid.contains(status))
            throw new RuntimeException("Invalid status: " + status);
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        order.setStatus(status);
        return toResponse(orderRepository.save(order));
    }

    // ── Stats helpers (Admin) ─────────────────────────────────────────────
    public long countOrders() { return orderRepository.count(); }

    public double getTotalRevenue() {
        return orderRepository.findAll().stream()
                .filter(o -> !"CANCELLED".equals(o.getStatus()))
                .mapToDouble(Order::getTotal).sum();
    }

    // ── DTO mapper ────────────────────────────────────────────────────────
    private OrderResponse toResponse(Order o) {
        List<OrderResponse.OrderItemDto> items = o.getItems().stream().map(i ->
            new OrderResponse.OrderItemDto(
                i.getProduct() != null ? i.getProduct().getId()       : null,
                i.getProduct() != null ? i.getProduct().getTitle()    : "Deleted product",
                i.getProduct() != null ? i.getProduct().getImageUrl() : "",
                i.getQuantity(), i.getPrice(), i.getPrice() * i.getQuantity()
            )
        ).toList();

        return new OrderResponse(
            o.getId(), o.getStatus(), o.getTotal(), o.getCreatedAt(),
            o.getPaymentMethod(),
            o.getFullName(), o.getPhone(), o.getAddressLine(),
            o.getCity(), o.getState(), o.getPincode(), items
        );
    }
}

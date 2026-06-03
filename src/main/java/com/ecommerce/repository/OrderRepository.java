// ============================================================
//  OrderRepository.java
// ============================================================
package com.ecommerce.repository;

import com.ecommerce.model.Order;
import com.ecommerce.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    /**
     * Returns all orders for a given user, most recent first.
     * Used on the My Orders page.
     */
    List<Order> findByUserOrderByCreatedAtDesc(User user);
}

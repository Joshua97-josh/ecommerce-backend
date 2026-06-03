// ============================================================
//  CartRepository.java
// ============================================================
package com.ecommerce.repository;

import com.ecommerce.model.Cart;
import com.ecommerce.model.User;
import com.ecommerce.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CartRepository extends JpaRepository<Cart, Long> {

    /** Returns all cart items for a given user */
    List<Cart> findByUser(User user);

    /** Finds a specific cart item by user + product (to update quantity) */
    Optional<Cart> findByUserAndProduct(User user, Product product);

    /** Removes all cart items for a user (used after order placement) */
    void deleteByUser(User user);
}

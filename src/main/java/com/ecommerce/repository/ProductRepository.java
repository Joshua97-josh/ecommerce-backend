// ============================================================
//  ProductRepository.java
// ============================================================
package com.ecommerce.repository;

import com.ecommerce.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    /** Returns all products in a given category (case-sensitive) */
    List<Product> findByCategory(String category);

    /**
     * Full-text search on title and description.
     * Uses LIKE — for better performance consider MySQL FULLTEXT index.
     */
    List<Product> findByTitleContainingIgnoreCaseOrDescriptionContainingIgnoreCase(
            String title, String description);
}

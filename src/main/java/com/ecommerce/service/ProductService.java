package com.ecommerce.service;

import com.ecommerce.model.Product;
import com.ecommerce.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;

    public List<Product> getAllProducts(String category, String search) {
        if (search != null && !search.isBlank())
            return productRepository.findByTitleContainingIgnoreCaseOrDescriptionContainingIgnoreCase(search, search);
        if (category != null && !category.isBlank())
            return productRepository.findByCategory(category);
        return productRepository.findAll();
    }

    public Product getProductById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found: " + id));
    }

    public Product createProduct(Product product) { return productRepository.save(product); }

    public Product updateProduct(Long id, Product updated) {
        Product existing = getProductById(id);
        existing.setTitle(updated.getTitle());
        existing.setDescription(updated.getDescription());
        existing.setPrice(updated.getPrice());
        existing.setStock(updated.getStock());
        existing.setImageUrl(updated.getImageUrl());
        existing.setCategory(updated.getCategory());
        return productRepository.save(existing);
    }

    public void deleteProduct(Long id) { productRepository.delete(getProductById(id)); }

    public List<String> getAllCategories() {
        return productRepository.findAll().stream()
                .map(Product::getCategory).distinct().sorted().toList();
    }

    public long countProducts() { return productRepository.count(); }
}

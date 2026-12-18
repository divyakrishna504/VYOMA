
package com.vyoma.service;

import com.vyoma.dto.ProductResponse;
import com.vyoma.entity.Product;
import com.vyoma.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public List<ProductResponse> getAllProducts() {
        return productRepository.findByActiveTrueOrderByNameAsc()
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    public ProductResponse getProductById(Long id) {
        Product product = productRepository.findById(id)
                .filter(Product::isActive)
                .orElseThrow(() -> new ProductNotFoundException("Product not found with ID: " + id));

        return convertToResponse(product);
    }

    public ProductResponse getProductBySlug(String slug) {
        Product product = productRepository.findBySlug(slug)
                .filter(Product::isActive)
                .orElseThrow(() -> new ProductNotFoundException("Product not found: " + slug));

        return convertToResponse(product);
    }

    public List<ProductResponse> searchProducts(String keyword) {
        return productRepository
                .findByNameContainingIgnoreCaseAndActiveTrueOrderByNameAsc(keyword)
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    public List<ProductResponse> getProductsByCategory(String categorySlug) {
        return productRepository
                .findByCategorySlugAndActiveTrueOrderByNameAsc(categorySlug)
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    public List<ProductResponse> getFeaturedProducts() {
        return productRepository.findByActiveTrueOrderByNameAsc()
                .stream()
                .limit(6)
                .map(this::convertToResponse)
                .toList();
    }

    private ProductResponse convertToResponse(Product product) {
        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getSlug(),
                product.getDescription(),
                product.getPrice(),
                product.getStockQuantity(),
                product.getRating(),
                product.getImageUrl(),
                product.getCategory().getName(),
                product.getCategory().getSlug(),
                product.getCreatedAt(),
                product.isActive()
        );
    }
}

package com.vyoma.service;

import com.vyoma.dto.AdminProductForm;
import com.vyoma.dto.ProductResponse;
import com.vyoma.entity.Category;
import com.vyoma.entity.Product;
import com.vyoma.repository.CategoryRepository;
import com.vyoma.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.Normalizer;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
@Transactional
public class AdminProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    public AdminProductService(ProductRepository productRepository, CategoryRepository categoryRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> getAllProducts() {
        return productRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ProductResponse getProduct(Long id) {
        return productRepository.findById(id)
                .map(this::toResponse)
                .orElseThrow(() -> new ProductNotFoundException("Product not found with ID: " + id));
    }

    @Transactional(readOnly = true)
    public AdminProductForm getProductForm(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException("Product not found with ID: " + id));
        AdminProductForm form = new AdminProductForm();
        form.setName(product.getName());
        form.setDescription(product.getDescription());
        form.setPrice(product.getPrice());
        form.setStockQuantity(product.getStockQuantity());
        form.setRating(product.getRating());
        form.setImageUrl(product.getImageUrl());
        form.setCategoryId(product.getCategory().getId());
        return form;
    }

    public void createProduct(AdminProductForm form) {
        Category category = findCategory(form.getCategoryId());
        Product product = new Product(
                form.getName().trim(),
                createSlug(form.getName()),
                trimToNull(form.getDescription()),
                form.getPrice(),
                form.getStockQuantity(),
                form.getRating(),
                trimToNull(form.getImageUrl()),
                category
        );
        productRepository.save(product);
    }

    public void updateProduct(Long id, AdminProductForm form) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException("Product not found with ID: " + id));

        product.setName(form.getName().trim());
        product.setSlug(createSlug(form.getName(), id));
        product.setDescription(trimToNull(form.getDescription()));
        product.setPrice(form.getPrice());
        product.setStockQuantity(form.getStockQuantity());
        product.setRating(form.getRating());
        product.setImageUrl(trimToNull(form.getImageUrl()));
        product.setCategory(findCategory(form.getCategoryId()));
    }

    public void deactivateProduct(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException("Product not found with ID: " + id));
        product.setActive(false);
    }

    private Category findCategory(Long categoryId) {
        return categoryRepository.findById(categoryId)
                .orElseThrow(() -> new CategoryNotFoundException("Selected category no longer exists."));
    }

    private String createSlug(String name) {
        String baseSlug = slugify(name);
        if (!productRepository.existsBySlug(baseSlug)) {
            return baseSlug;
        }
        return baseSlug + "-" + UUID.randomUUID().toString().substring(0, 8);
    }

    private String createSlug(String name, Long productId) {
        String baseSlug = slugify(name);
        return productRepository.findBySlug(baseSlug)
                .filter(existing -> !existing.getId().equals(productId))
                .map(existing -> baseSlug + "-" + UUID.randomUUID().toString().substring(0, 8))
                .orElse(baseSlug);
    }

    private String slugify(String value) {
        String normalized = Normalizer.normalize(value, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT);
        String slug = normalized.replaceAll("[^a-z0-9]+", "-").replaceAll("(^-|-$)", "");
        return slug.isBlank() ? "product-" + UUID.randomUUID().toString().substring(0, 8) : slug;
    }

    private String trimToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }

    private ProductResponse toResponse(Product product) {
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

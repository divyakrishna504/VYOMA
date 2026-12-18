package com.vyoma.repository;

import com.vyoma.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long> {
    Optional<Product> findBySlug(String slug);
    boolean existsBySlug(String slug);
    List<Product> findByActiveTrueOrderByNameAsc();
    List<Product> findByCategorySlugAndActiveTrueOrderByNameAsc(String categorySlug);
    List<Product> findByNameContainingIgnoreCaseAndActiveTrueOrderByNameAsc(String name);
}

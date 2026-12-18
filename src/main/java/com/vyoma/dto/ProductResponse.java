package com.vyoma.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ProductResponse(
        Long id,
        String name,
        String slug,
        String description,
        BigDecimal price,
        Integer stockQuantity,
        BigDecimal rating,
        String imageUrl,
        String categoryName,
        String categorySlug,
        LocalDateTime createdAt,
        boolean active
) {
}

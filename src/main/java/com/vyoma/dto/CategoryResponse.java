package com.vyoma.dto;

public record CategoryResponse(
        Long id,
        String name,
        String slug,
        String description
) {
}

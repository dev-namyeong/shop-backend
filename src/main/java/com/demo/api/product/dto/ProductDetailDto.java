package com.demo.api.product.dto;

public record ProductDetailDto(
        Long id,
        String name,
        int price,
        String description,
        String thumbnailUrl,
        String imageUrls,
        int stock,
        boolean inStock,
        Long version
) {}

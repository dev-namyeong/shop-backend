package com.demo.api.product.dto;

public record ProductBriefDto(
        Long id,
        String name,
        int price,
        String thumbnailUrl,
        boolean inStock
) {}




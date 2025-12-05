package com.demo.api.product.dto.admin;

import com.demo.api.product.domain.Product;

public record ProductAdminListItemResponse(
        Long id,
        String name,
        int price,
        Integer stock,
        boolean inStock,
        boolean deleted,
        String thumbnailUrl
) {
    public static ProductAdminListItemResponse from(Product p) {
        return new ProductAdminListItemResponse(
                p.getId(),
                p.getName(),
                p.getPrice(),
                p.getStock(),
                p.isInStock(),
                p.isDeleted(),
                p.getThumbnailUrl()
        );
    }
}

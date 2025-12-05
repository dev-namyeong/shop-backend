package com.demo.api.product.dto.admin;

import jakarta.validation.constraints.*;

public record ProductAdminUpdateRequest(
        @NotBlank @Size(max = 200) String name,
        @Min(0) int price,
        @Min(0) int stock,
        @Size(max = 2000) String description,
        @Size(max = 500) String thumbnailUrl,
        @Size(max = 5000) String imageUrls,
        // 낙관적 락: 클라이언트가 현재 버전을 보내줌
        Long version
) {}

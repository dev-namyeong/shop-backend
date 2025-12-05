package com.demo.api.product.dto.admin;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ProductAdminCreateRequest(
        @NotBlank @Size(max = 200) String name,
        @Min(0) int price,
        @Min(0) int stock,
        @Size(max = 2000) String description,
        @Size(max = 500) String thumbnailUrl,
        // 콤마(,)로 구분한 이미지 URL 문자열
        @Size(max = 5000) String imageUrls
) {}

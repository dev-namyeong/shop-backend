package com.demo.api.category.dto;

import com.demo.api.category.entity.Category;

import java.util.List;

public record CategoryTreeResponse(
        Long id,
        String name,
        int depth,
        boolean useYn,
        int sortOrder,
        List<CategoryTreeResponse> children
) {

    public static CategoryTreeResponse from(Category c) {

    }
}

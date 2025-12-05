package com.demo.api.category.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CategoryAdminCreateRequest(
        @NotBlank(message = "카테고리명을 입력해주세요.")
        String name,

        Long parentId,

        @NotNull(message = "정렬순서를 입력해주세요.")
        Integer sortOrder,

        @NotNull(message = "사용 여부를 입력해주세요.")
        Boolean useYn
) {}

package com.demo.api.category.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CategoryAdminUpdateRequest(
        @NotBlank(message = "카테고리명을 입력해주세요.")
        String name,

        Long parentId,          // 부모를 바꿀 수도 있음 (루트로 변경 시 null)

        @NotNull(message = "정렬순서를 입력해주세요.")
        Integer sortOrder,

        @NotNull(message = "사용 여부를 입력해주세요.")
        Boolean useYn
) {}

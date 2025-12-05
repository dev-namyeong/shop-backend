package com.demo.api.global;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ApiResponse<T>(
        boolean success, // 성공 여부
        T data, // 성공 시 데이터 (예: 상품 목록)
        String message, // 실패 시 사용자에게 보여줄 메시지
        String code // 에러 코드
) {
    public static <T> ApiResponse<T> ok(T data) {
        return new ApiResponse<>(true, data, null, null);
    }
    public static ApiResponse<Void> ok() {
        return new ApiResponse<>(true, null, null, null);
    }
    public static ApiResponse<Void> fail(String message) {
        return new ApiResponse<>(false, null, message, null);
    }
    public static ApiResponse<Void> fail(String message, String code) {
        return new ApiResponse<>(false, null, message, code);
    }
}

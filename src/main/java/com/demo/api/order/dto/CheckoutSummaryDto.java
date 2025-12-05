package com.demo.api.order.dto;

import com.demo.api.cart.dto.CartResponse;

import java.util.List;

public record CheckoutSummaryDto(
        boolean ok, // 문제 (issues) 없으면 true -> 결제 진행 가능
        CartResponse cart, // 현재 장바구니 스냅샷
        List<CheckoutIssue> issues
) {
}

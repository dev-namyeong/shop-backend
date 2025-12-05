package com.demo.api.order.dto;

public record CheckoutIssue(
        Long productId,
        String productName,
        String type,      // OUT_OF_STOCK, PRICE_CHANGED, (추가예정: INSUFFICIENT_STOCK)
        String message
) {}

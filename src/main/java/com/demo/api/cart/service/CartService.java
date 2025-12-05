package com.demo.api.cart.service;

import com.demo.api.cart.dto.CartResponse;

public interface CartService {

    // 장바구니에 상품 담기
    void addItem(Long userId, Long productId, int qty);

    // 장바구니 조회
    CartResponse getCart(Long userId);

    // 장바구니 항목 수량 변경
    void updateQty(Long userId, Long cartItemId, int qty);

    // 특정 항목 삭제
    void removeItem(Long userId, Long cartItemId);

    // 장바구니 비우기
    void clear(Long userId);


}

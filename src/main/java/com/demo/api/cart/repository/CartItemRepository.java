package com.demo.api.cart.repository;

import com.demo.api.cart.domain.CartItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {

    /** 이 상품을 담은 장바구니 항목을 모두 제거 (FK 충돌 예방용) */
    long deleteByProductId(Long productId);

    /** 이 상품이 장바구니에 담겨 있는지 여부 (사전 안내/검증용) */
    boolean existsByProductId(Long productId);
}

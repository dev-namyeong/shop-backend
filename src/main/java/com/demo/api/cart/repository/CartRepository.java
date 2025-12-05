package com.demo.api.cart.repository;

import com.demo.api.cart.domain.Cart;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface CartRepository extends JpaRepository<Cart, Long> {
    // Optional : "값이 있을 수도, 없을 수도 있는 상태"를 표현하는 래퍼(wrapper) 클래스
    Optional<Cart> findByUserId(Long userId);

    // JPA에서 장바구니(Cart) + 장바구니 항목(items) + 상품(product)을 한 번에 가져오기 위한 쿼리
    @Query("""
        select distinct c
        from Cart c
        left join fetch c.items i
        left join fetch i.product p
        where c.userId = :userId
    """)
    // = Cart 엔티티를 기준으로 장바구니 하나(c)를 조회하겠다는 뜻. distinct는 "중복 제거" 역할
    // = Cart를 기준으로 쿼리 시작
    // = Cart와 CartItem(장바구니 항목)을 왼쪽 조인(left join) 하면서 즉시 로딩(fetch)
    // = 각 CartItem에 연결된 Product(상품) 도 같이 조인해서 즉시 로딩
    // = 특정 사용자(userId)의 장바구니만 조회
    Optional<Cart> findByUserIdWithItemsAndProduct(@Param("userId") Long userId);
}

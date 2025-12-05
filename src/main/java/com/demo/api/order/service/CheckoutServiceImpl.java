package com.demo.api.order.service;

import com.demo.api.cart.domain.Cart;
import com.demo.api.cart.dto.CartItemDto;
import com.demo.api.cart.dto.CartResponse;
import com.demo.api.cart.repository.CartRepository;
import com.demo.api.order.dto.CheckoutIssue;
import com.demo.api.order.dto.CheckoutSummaryDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

// 결제 전에 장바구니를 점검(precheck)해서 품절 이슈가 있으면 알려주는 서비스
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CheckoutServiceImpl implements CheckoutService {

    private final CartRepository cartRepository;

    @Override
    public CheckoutSummaryDto precheck(Long userId) {
        // 장바구니 + 아이템 + 상품 한번에 조회
        Cart cart = cartRepository.findByUserIdWithItemsAndProduct(userId)
                .orElseThrow(() -> new IllegalArgumentException("장바구니가 없습니다."));

        // cart.getItems()를 스트림으로 돌려 CartItemDto로 매핑
        var items = cart.getItems().stream()
                .map(it -> new CartItemDto(
                        it.getId(), // cart_item PK
                        it.getProduct().getId(), // 상품정보
                        it.getProduct().getName(), // 상품정보
                        it.getProduct().getThumbnailUrl(), // 상품정보
                        it.getProduct().getPrice(), // 상품정보
                        it.getQuantity() // 담긴 수량
                ))
                .toList();
        // 이미 만들어진 List<CartItemDto>를 필드에 통째로 넣는(대입) 코드
        CartResponse cartDto = new CartResponse(items);


        // 검증 : 품절 + 가격 변경
        List<CheckoutIssue> issues = new ArrayList<>();

        // 1) 품절
        cart.getItems().forEach(it -> {
            if(!it.getProduct().isInStock()){
                issues.add(new CheckoutIssue(
                        it.getProduct().getId(),
                        it.getProduct().getName(),
                        "OUT_OF_STOCK",
                        "품절된 상품이 포함되어 있습니다."
                ));
            }
        });

        // 2) 가격 변경
        cart.getItems().forEach(it ->{
            int oldPrice = it.getUnitPrice();
            int currentPrice = it.getProduct().getPrice();
            if (oldPrice != currentPrice) {
                issues.add(new CheckoutIssue(
                        it.getProduct().getId(),
                        it.getProduct().getName(),
                        "PRICE_CHANGED",
                        "상품 가격이 변경되었습니다.(" + oldPrice + "->" + currentPrice + ")"
                ));
            }
        });

        // 3) 재고 부족
        cart.getItems().forEach(it -> {
            int qty = it.getQuantity();
            int stock = it.getProduct().getStock();
            if (stock < qty) {
                issues.add(new CheckoutIssue(
                        it.getProduct().getId(),
                        it.getProduct().getName(),
                        "INSUFFICIENT_STOCK",
                        "재고가 부족합니다. (요청: " + qty + ", 재고: " + stock + ")"
                ));
            }
        });

        boolean ok = issues.isEmpty(); // 이슈 없으면 결제 진행 가능
        return new CheckoutSummaryDto(ok, cartDto, issues);
    }
}



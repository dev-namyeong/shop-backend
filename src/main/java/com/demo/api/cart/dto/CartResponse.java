package com.demo.api.cart.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

@Getter
@NoArgsConstructor
@AllArgsConstructor // 모든 필드를 매개변수로 받는 생성자 자동 생성
public class CartResponse {
    private List<CartItemDto> items;

    public int getTotal() {
        return items.stream().mapToInt(CartItemDto::getLineTotal).sum();
    }
}

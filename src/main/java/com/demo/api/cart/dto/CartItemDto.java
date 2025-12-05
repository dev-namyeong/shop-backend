package com.demo.api.cart.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class CartItemDto {
    private Long cartItemId;
    private Long productId;
    private String name;
    private String thumbnailUrl;
    private int price;
    private int quantity;

    public int getLineTotal() {
        return price * quantity;
    }

}

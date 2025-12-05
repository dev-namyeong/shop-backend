package com.demo.api.product.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class ProductSearchCond {
    private Long categoryId;    // 지금은 미사용(카테고리 붙일 예정)
    private String query;       // 키워드
    private String sort;        // RECENT | PRICE_ASC | PRICE_DESC
}

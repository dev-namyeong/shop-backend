package com.demo.api.product.controller;

import com.demo.api.product.service.ProductQueryService;
import com.demo.api.product.dto.ProductBriefDto;
import com.demo.api.product.dto.ProductDetailDto;
import com.demo.api.product.dto.ProductSearchCond;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/products")
public class ProductUserApiController {

    private final ProductQueryService productQueryService;
    // productQueryService 변수 안에는 ProductQueryServiceImpl 인스턴스가 들어있음

    /**
     * 상품 목록 (검색/정렬/페이징)
     * GET /api/products?q=키워드&categoryId=1&sort=RECENT&page=0&size=12
     */
    @GetMapping
    // "한 페이지에 담길 데이터 목록과 그에 대한 메타 정보"를 정의
    public Page<ProductBriefDto> list(@RequestParam(required = false) Long categoryId,
                                      @RequestParam(defaultValue = "") String q,
                                      @RequestParam(defaultValue = "RECENT") String sort,
                                      @RequestParam(defaultValue = "0") int page, // 페이지 번호(0부터 시작), 기본값 "0"
                                      @RequestParam(defaultValue = "12") int size) {

        // ProductSearchCond를 빌더 패턴으로 생성. 검색/정렬에 필요한 조건 DTO를 하나로 묶어 서비스에 전달
        var cond = ProductSearchCond.builder()
                .categoryId(categoryId)
                .query(q)
                .sort(sort)
                .build();

        return productQueryService.getProducts(cond, PageRequest.of(page, size));
    }

    /**
     * 상품 상세
     * GET /api/products/{id}
     */
    @GetMapping("/{id}")
    public ProductDetailDto detail(@PathVariable Long id) {
        return productQueryService.getProductDetail(id);
    }
}
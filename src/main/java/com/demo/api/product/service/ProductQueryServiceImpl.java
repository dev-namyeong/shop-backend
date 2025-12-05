package com.demo.api.product.service;

import com.demo.api.product.domain.Product;
import com.demo.api.product.dto.ProductBriefDto;
import com.demo.api.product.dto.ProductDetailDto;
import com.demo.api.product.dto.ProductSearchCond;
import com.demo.api.product.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProductQueryServiceImpl implements ProductQueryService {

    private final ProductRepository productRepository;

    @Override
    // getProduct(): 상품 목록을 조회하는 서비스 메서드
    // ProductSearchCond cond: 검색조건(키워드, 검색방식 등)을 담은 DTO
    // Pageable pageable: 페이지 번호, 페이지 크기, 정렬 기준 등을 담은 스프링 객체
    // 반환값은 Page<ProductBriefDto>: 한 페이지 분량의 상품 요약 데이터 목록
    public Page<ProductBriefDto> getProducts(ProductSearchCond cond, Pageable pageable) {
        String q = (cond != null && cond.getQuery() != null) ? cond.getQuery().trim() : null;
        // cond가 null이 아니고, cond.getQuery()도 null이 아니면 -> .trim()으로 공백 제거한 검색어를 변수 q에 저장
        // 그 외에는 null로 둬서 전체 상품 조회로 처리

        Page<Product> page = (q != null && !q.isBlank())
                ? productRepository.findByNameContainingIgnoreCase(q, pageable)
                // 상품 이름에 검색어가 포함된 데이터를 대소문자 구분 없이 찾아옴
                : productRepository.findAll(pageable);
                // 검색어가 없으면 전체 상품 목록 반환. 반환 결과는 Page<Product>타입으로 받음

        return page.map(p -> new ProductBriefDto(
                p.getId(),
                p.getName(),
                p.getPrice(),
                p.getThumbnailUrl(),
                p.isInStock()
        ));
    }

    @Override
    public ProductDetailDto getProductDetail(Long id) {
        Product p = productRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("상품이 없습니다: " + id));

        return new ProductDetailDto(
                p.getId(),
                p.getName(),
                p.getPrice(),
                p.getDescription(),
                p.getThumbnailUrl(),
                p.getImageUrls(),
                p.getStock(),
                p.isInStock(),
                p.getVersion()
        );
    }
}
package com.demo.api.product.service;

import com.demo.api.product.dto.ProductBriefDto;
import com.demo.api.product.dto.ProductDetailDto;
import com.demo.api.product.dto.ProductSearchCond;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ProductQueryService {
    Page<ProductBriefDto> getProducts(ProductSearchCond cond, Pageable pageable);
    ProductDetailDto getProductDetail(Long id);
}

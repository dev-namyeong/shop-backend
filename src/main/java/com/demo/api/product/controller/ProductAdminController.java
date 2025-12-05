package com.demo.api.product.controller;

import com.demo.api.global.ApiResponse;
import com.demo.api.product.dto.admin.ProductAdminCreateRequest;
import com.demo.api.product.dto.admin.ProductAdminListItemResponse;
import com.demo.api.product.dto.admin.ProductAdminUpdateRequest;
import com.demo.api.product.dto.admin.ProductIdResponse;
import com.demo.api.product.service.ProductAdminService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;


/**
 * 관리자 전용 상품 관리 컨트롤러
 */
@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/admin/products")
public class ProductAdminController {

    private final ProductAdminService productAdminService;

    /** ✅ 관리자 전용: 숨김 포함 상품 목록 */
    @GetMapping // GET/api/admin/products를 호출하면 이 메서드가 실행됨
    @PreAuthorize("hasRole('ADMIN')") // 이 메서드는 ADMIN 역할만 접근 가능하도록 제한
    public ApiResponse<Page<ProductAdminListItemResponse>> adminList( // 관리자용 상품 목록을 페이지 단위(Page)로 감싸서 전달. 또 각각의 요소는 ProductAdminListItemResponse DTO
            @PageableDefault(size = 100) Pageable pageable //스프링이 자동으로 페이지 정보 생성해 줌
    ) {
        log.info("[ProductAdminController] GET /api/admin/products (admin list)"); // 로그 출력. 관리자 상품 리스트 조회 요청이 왔다는 것을 서버 로그에 남김
        return ApiResponse.ok(productAdminService.getAdminList(pageable));
    }

    /** 등록 */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<ProductIdResponse> create(@RequestBody @Valid ProductAdminCreateRequest req) {
        log.info("[ProductAdminController] POST /api/admin/products");
        return ApiResponse.ok(productAdminService.create(req));
    }

    /** 수정 (전체 필드) */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Void> update(@PathVariable Long id, @RequestBody @Valid ProductAdminUpdateRequest req) {
        log.info("[ProductAdminController] PUT /api/admin/products/{}", id);
        productAdminService.update(id, req);
        return ApiResponse.ok();
    }

    /** 삭제(소프트 삭제: 숨김) */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        log.info("[ProductAdminController] DELETE /api/admin/products/{}", id);
        productAdminService.delete(id);
        return ApiResponse.ok();
    }

    /** 완전 삭제 (DB에서 물리 삭제) */
    @DeleteMapping("/{id}/hard")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Void> hardDelete(@PathVariable Long id) {
        log.info("[ProductAdminController] DELETE /api/admin/products/{}/hard", id);
        productAdminService.hardDelete(id);
        return ApiResponse.ok();
    }

    /** 숨김 해제(복구) */
    @PatchMapping("/{id}/restore")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Void> restore(@PathVariable Long id) {
        log.info("[ProductAdminController] PATCH /api/admin/products/{}/restore", id);
        productAdminService.restore(id);
        return ApiResponse.ok();
    }

    /** 가격만 변경 */
    @PatchMapping("/{id}/price")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Void> changePrice(@PathVariable Long id, @RequestParam int price) {
        log.info("[ProductAdminController] PATCH /api/admin/products/{}/price?price={}", id, price);
        productAdminService.changePrice(id, price);
        return ApiResponse.ok();
    }

    /** 재고 절대값 변경 */
    @PatchMapping("/{id}/stock")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Void> changeStock(@PathVariable Long id, @RequestParam int stock) {
        log.info("[ProductAdminController] PATCH /api/admin/products/{}/stock?stock={}", id, stock);
        productAdminService.changeStock(id, stock);
        return ApiResponse.ok();
    }

    /** 재고 증가/감소 */
    @PatchMapping("/{id}/stock/increase")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Void> increaseStock(@PathVariable Long id, @RequestParam int delta) {
        log.info("[ProductAdminController] PATCH /api/admin/products/{}/stock/increase?delta={}", id, delta);
        productAdminService.increaseStock(id, delta);
        return ApiResponse.ok();
    }

    @PatchMapping("/{id}/stock/decrease")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Void> decreaseStock(@PathVariable Long id, @RequestParam int delta) {
        log.info("[ProductAdminController] PATCH /api/admin/products/{}/stock/decrease?delta={}", id, delta);
        productAdminService.decreaseStock(id, delta);
        return ApiResponse.ok();
    }
}

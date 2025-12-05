package com.demo.api.product.service;

import com.demo.api.cart.repository.CartItemRepository;
import com.demo.api.product.domain.Product;
import com.demo.api.product.dto.admin.ProductAdminCreateRequest;
import com.demo.api.product.dto.admin.ProductAdminListItemResponse;
import com.demo.api.product.dto.admin.ProductAdminUpdateRequest;
import com.demo.api.product.dto.admin.ProductIdResponse;
import com.demo.api.product.repository.ProductRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Transactional
public class ProductAdminService {

    private final ProductRepository productRepository;
    private final CartItemRepository cartItemRepository;

    /** 관리자 전용: 숨김 포함 상품 목록 조회 */
    public Page<ProductAdminListItemResponse> getAdminList(Pageable pageable) {
        return productRepository
                .findAllIncludingDeleted(pageable)
                .map(ProductAdminListItemResponse::from);
    }

    public ProductIdResponse create(@Valid ProductAdminCreateRequest req) {
        Product p = Product.create(
                req.name(),
                req.price(),
                req.stock(),
                req.description(),
                req.thumbnailUrl(),
                req.imageUrls()
        );
        productRepository.save(p);
        return new ProductIdResponse(p.getId());
    }

    public void update(Long id, @Valid ProductAdminUpdateRequest req) {
        Product p = productRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("상품이 없습니다: " + id));

        // (선택) 낙관적 락 선제 체크 — 사용자 친화 메시지
        if (req.version() != null && !req.version().equals(p.getVersion())) {
            throw new IllegalArgumentException("이미 수정된 상품입니다. 새로고침 후 다시 시도해주세요.");
        }

        // 엔티티의 행위 메서드로 변경
        p.changeBasic(req.name(), req.description(), req.thumbnailUrl(), req.imageUrls());
        p.changePrice(req.price());
        p.changeStock(req.stock());
        // dirty checking으로 자동 업데이트
    }

    // 삭제 -> 소프트 삭제(숨김)
    public void delete(Long id){
        Product p = productRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("상품이 없습니다 : " + id));

        // 1) 장바구니 참조 선제 제거 (FK 충돌 방지)
        cartItemRepository.deleteByProductId(id);

        // 2) 숨김 처리 (소프트 삭제)
        p.markDeleted();
        // @SQLDelete가 있으므로 productRepository.delete(p)로 호출해도 실제 UPDATE로 변환됨.
        // 하지만 markDeleted() 호출만으로도 dirty checking 이 작동하여 UPDATE 반영.
    }

    // 숨김 해체(복구)
    public void restore(Long id) {
        // 숨김 포함 조회 (Repository에 findByIdIncludingDeleted 필요)
        Product p = productRepository.findByIdIncludingDeleted(id)
                .orElseThrow(() -> new EntityNotFoundException("상품이 없습니다: " + id));

        if (!p.isDeleted()) {
            // 이미 노출 중이면 그냥 종료 (무해함)
            return;
        }
        p.restore();
    }

    /** 완전 삭제 (DB에서 물리적으로 삭제) */
    public void hardDelete(Long id) {
        // 숨김 포함으로 존재 여부 확인
        Product p = productRepository.findByIdIncludingDeleted(id)
                .orElseThrow(() -> new EntityNotFoundException("상품이 없습니다: " + id));

        // 1) 장바구니 참조 선제 제거
        cartItemRepository.deleteByProductId(id);

        // 2) 실제 DB에서 삭제
        productRepository.hardDeleteById(id);
    }

    public void changePrice(Long id, int newPrice) {
        Product p = productRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("상품이 없습니다: " + id));
        p.changePrice(newPrice);
    }

    public void changeStock(Long id, int newStock) {
        Product p = productRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("상품이 없습니다: " + id));
        p.changeStock(newStock);
    }

    public void increaseStock(Long id, int delta) {
        Product p = productRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("상품이 없습니다: " + id));
        p.increaseStock(delta);
    }

    public void decreaseStock(Long id, int delta) {
        Product p = productRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("상품이 없습니다: " + id));
        p.decreaseStock(delta);
    }
}

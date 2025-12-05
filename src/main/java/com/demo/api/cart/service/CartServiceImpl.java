package com.demo.api.cart.service;

import com.demo.api.cart.domain.Cart;
import com.demo.api.cart.dto.CartItemDto;
import com.demo.api.cart.dto.CartResponse;
import com.demo.api.cart.repository.CartRepository;
import com.demo.api.product.domain.Product;
import com.demo.api.product.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true) // 기본은 읽기 트랜잭션
public class CartServiceImpl implements CartService {

    private final CartRepository cartRepository;
    private final ProductRepository productRepository;

    /** 유저 장바구니 찾아오고(아이템/상품까지 fetch join), 없으면 생성 */
    private Cart getOrCreateCartWithItems(Long userId) {
        return cartRepository.findByUserIdWithItemsAndProduct(userId)
                .orElseGet(() -> cartRepository.save(Cart.createFor(userId)));
    }

    /** 유저 장바구니만 조회(없으면 예외) */
    private Cart getCartWithItemsOrThrow(Long userId) {
        return cartRepository.findByUserIdWithItemsAndProduct(userId)
                .orElseThrow(() -> new IllegalArgumentException("장바구니가 없습니다."));
    }

    /** 장바구니 담기 */
    @Override
    @Transactional
    public void addItem(Long userId, Long productId, int qty) {
        if (qty <= 0) throw new IllegalArgumentException("수량은 1 이상이어야 합니다.");

        Cart cart = getOrCreateCartWithItems(userId);

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("상품이 없습니다: " + productId));

        // 소프트 삭제(숨김)된 상품 방지
        if (product.isDeleted()) {
            throw new IllegalArgumentException("삭제(숨김)된 상품은 장바구니에 담을 수 없습니다.");
        }

        if (!product.isInStock()) {
            throw new IllegalArgumentException("품절 상품입니다.");
        }

        // 도메인 메서드가 (같은 상품 존재 시) 수량 병합하도록 구현되어 있다고 가정
        // (DB에는 (cart_id, product_id) 유니크 인덱스를 권장)
        cart.addProduct(product, qty);
    }

    /** 장바구니 조회 */
    @Override
    public CartResponse getCart(Long userId) {
        Cart cart = getOrCreateCartWithItems(userId);

        List<CartItemDto> items = cart.getItems().stream()
                .map(it -> new CartItemDto(
                        it.getId(),
                        it.getProduct().getId(),
                        it.getProduct().getName(),
                        it.getProduct().getThumbnailUrl(),
                        it.getProduct().getPrice(),
                        it.getQuantity()
                ))
                .toList();

        return new CartResponse(items);
    }

    /** 수량 변경 */
    @Override
    @Transactional
    public void updateQty(Long userId, Long cartItemId, int qty) {
        if (qty <= 0) throw new IllegalArgumentException("수량은 1 이상이어야 합니다.");

        Cart cart = getCartWithItemsOrThrow(userId);

        // 소유권 검증: cartItemId가 내 카트 항목인지 확인
        var item = cart.getItems().stream()
                .filter(i -> i.getId().equals(cartItemId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("해당 항목이 현재 사용자의 장바구니에 없습니다."));

        Product p = item.getProduct();

        // 소프트 삭제(숨김)된 상품 수량 변경 방지
        if (p.isDeleted()) {
            throw new IllegalArgumentException("삭제(숨김)된 상품은 수량을 변경할 수 없습니다.");
        }

        if (!p.isInStock() /* || qty > p.getStock() */) {
            throw new IllegalArgumentException("품절 또는 재고 부족 상품입니다.");
        }

        cart.changeQuantity(cartItemId, qty);
    }

    /** 항목 삭제 */
    @Override
    @Transactional
    public void removeItem(Long userId, Long cartItemId) {
        Cart cart = getCartWithItemsOrThrow(userId);

        boolean owned = cart.getItems().stream().anyMatch(i -> i.getId().equals(cartItemId));
        if (!owned) throw new IllegalArgumentException("해당 항목이 현재 사용자의 장바구니에 없습니다.");

        cart.removeItem(cartItemId);
    }

    /** 장바구니 비우기 */
    @Override
    @Transactional
    public void clear(Long userId) {
        Cart cart = getCartWithItemsOrThrow(userId);
        cart.clear();
    }
}

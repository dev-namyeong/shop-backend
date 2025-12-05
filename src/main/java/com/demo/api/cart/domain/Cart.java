package com.demo.api.cart.domain;

import com.demo.api.product.domain.Product;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;


import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Entity
@Table(name="carts")
@Getter
@NoArgsConstructor(access = lombok.AccessLevel.PROTECTED)
public class Cart {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private Long userId;

    @OneToMany(mappedBy="cart", cascade=CascadeType.ALL, orphanRemoval = true)
    private List<CartItem> items = new ArrayList<>();

    private Cart(Long userId) {
        if (userId == null) throw new IllegalArgumentException("userId가 필요합니다.");
        this.userId = userId;
    }
    public static Cart createFor(Long userId) {
        return new Cart(userId);
    }
    // 장바구니의 총 금액을 계산해서 int로 반환하는 메서드
    public int totalAmount() {
        return items.stream() // 모드 CartItem
                .mapToInt(CartItem::lineTotal) // 각 항목 금액 (CartItem에 대해 lineTotal()메서드를 호출해서 int스트림으로 매핑)
                .sum(); // 모두 더함
    }
    // 장바구니 안에 특정 상품(productId)이 이미 담겨 있는지 찾는 메서드
    public Optional<CartItem> findItemByProductId(Long productId) {
        return items.stream().filter(i -> i.getProduct().getId().equals(productId)).findFirst();
    } // 예전에 담은 상품이면 그 항목(CartItem)을 반환하고(ex: Optional.of(CartItem{id=1,product=아이폰, qty=1})), 없으면 Optional.empty()를 반환

    public Optional<CartItem> findItemById(Long cartItemId) {
        return items.stream().filter(i -> i.getId().equals(cartItemId)).findFirst();
    }
    // productId : 이 상품이 어떤 물건인지 알려주는 ID(상품 자체의 식별자)
    // cartItemId : 그 물건이 장바구니 안에서 어떤 행(ROW)에 저장돼 있는지 알려주는 ID(장바구니 안에서 그 상품이 들어 있는 항목의 식별자)

    // 동일 상품이 있으면 수량 증가, 없으면 새 항목 추가
    public void addProduct(Product product, int qty) {
        validateQty(qty);
        if (product == null) throw new IllegalArgumentException("상품이 없습니다.");
        if (!product.isInStock()) throw new IllegalArgumentException("품절 상품입니다.");

        var existing = findItemByProductId(product.getId());
        if (existing.isPresent()) {
            existing.get().increase(qty);
            return;
        }
        CartItem item = CartItem.of(this, product, qty);
        _attachItem(item);
    }

    // 특정 항목 수량 변경
    public void changeQuantity(Long cartItemId, int newQty) {
        var item = findItemById(cartItemId)
                .orElseThrow(() -> new IllegalArgumentException("장바구니 항목이 없습니다."));
        item.changeTo(newQty);
    }

    // 항목 제거
    public void removeItem(Long cartItemId) {
        var item = findItemById(cartItemId)
                .orElseThrow(() -> new IllegalArgumentException("장바구니 항목이 없습니다."));
        this.items.remove(item);
    }

    // 전부 비우기
    public void clear() {
        this.items.clear();
    }

    private void validateQty(int qty) {
        if (qty <= 0) throw new IllegalArgumentException("수량은 1이상이어야 합니다.");
    }

    // Cart <-> CartItem 양방향 연관관계를 올바르게 "연결"하기 위한 편의 메서드
    void _attachItem(CartItem item) {
        item._attachTo(this); // CartItem 입장에서 "내가 이 Cart에 속해있다" 표시
        this.items.add(item); // Cart 입장에서 리스트에 추가
    } // ex) cart._attachItem(item); : 이 장바구니에 이 항목을 추가하고, 그 항목의 cart 필드도 동시에 나(this)로 지정
}

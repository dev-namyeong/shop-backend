package com.demo.api.cart.domain;

import com.demo.api.product.domain.Product;
import jakarta.persistence.*;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(
        name = "cart_items",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uq_cart_item_cart_product", // DB에 만들어질 유니크 제약조건의 이름 짓기
                        columnNames = {"cart_id", "product_id"} // 중복을 금지할 컬럼 조합
                )
        }
) // = 같은 카트(cart_id) 안에서 같은 상품(product_id)을 가진 CartItem은 하나만 존재해야 한다.
  // = CartItem을 찾는 기준은 cart_id 와 product_id의 조합이며, CartItem.id는 그 조합에 대해 DB가 부여한 고유 번호이다.
@Getter
@NoArgsConstructor(access = lombok.AccessLevel.PROTECTED)
// 기본 생성자(파라미터 없는 생성자)를 자동으로 만들되, 그 접근 범위를 protected로 제한
// 데이터 무결성을 위함 (개발자가 실수로 불완전한 CartItem객체를 만드는 것을 방지하기 위함)
@EqualsAndHashCode(onlyExplicitlyIncluded = true)

public class CartItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include // equals()랑 hashCode()는 오직 id 값만 보고 판단(= id가 같으면 같은 객체로 간주해라)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    //CartItem을 조회할 때,Cart객체는 즉시 불러오지 말고 필요할 때(load 시점) 부름 (불필요한 JOIN방지 -> 성능 최적화)
    // optional = false : CartItem은 Cart가 없이 존재 불가
    @JoinColumn(name="cart_id", nullable = false)
    // cart_id로 연결(DB에 외래키 cart_id 생성), Cart없는 CartItem 불가
    private Cart cart;

    @ManyToOne(fetch=FetchType.LAZY, optional = false)
    // optional = false : CartItem은 Product가 없이 존재 불가
    @JoinColumn(name="product_id", nullable = false)
    private Product product;

    @Column(nullable = false)
    private int quantity;

    @Column(name = "unit_price", nullable = false)
    private int unitPrice;

    // 올바른 CartItem만 생성 되도록 강제
    private CartItem(Cart cart, Product product, int quantity) {
        if (cart == null) throw new IllegalArgumentException("cart가 필요합니다.");
        if (product == null) throw new IllegalArgumentException("product가 필요합니다.");
        changeTo(quantity); // 검증 포함
        this.cart = cart;
        this.product = product;
        this.unitPrice = product.getPrice();
    }

    public static CartItem of(Cart cart, Product product, int quantity) {
        return new CartItem(cart, product, quantity);
    }

    // 수량 증가
    public void increase(int delta) {
        if (delta <= 0) throw new IllegalArgumentException("증가 수량은 1 이상이어야 합니다");
        this.quantity += delta;
    }

    // 수량 감소
    public void decrease(int delta) {
        if (delta <= 0) throw new IllegalArgumentException("감소 수량은 1 이상이어야 합니다.");
        if (this.quantity - delta < 1) throw new IllegalArgumentException("수량은 1 미만이 될 수 없습니다.");
        this.quantity -= delta;
    }

    // 수량 변경(절대값)
    public void changeTo(int newQty) {
        if (newQty <= 0) throw new IllegalArgumentException("수량은 1 이상이어야 합니다.");
        this.quantity = newQty;
    }

    public int lineTotal() {
        return unitPrice * quantity; // 담을 당시 단가 기준
    }

    void _attachTo(Cart cart) {
        if (cart == null) throw new IllegalArgumentException("cart가 필요합니다.");
        // null 카트 금지
        if (this.cart != null && !this.cart.equals(cart)) {
            throw new IllegalArgumentException("다른 장바구니로 CartItem을 이동할 수 없습니다.");
            // 이미 Cart에 연결되어 있는데 다른 Cart로 갈아끼우려 하면 차단
        }
        this.cart = cart;
    }
    // = CartItem은 처음 연결될 때만 카트를 가질 수 있고, 그 뒤엔 바뀌면 안된다.
    // = '이동할 일은 없지만 혹시 모를 이동 시도'를 미리 차단하는 '방어 코드'
    // CartItem._attachTo()는 Cart에서 내부적으로 호출되는 하위 메서드이기 때문에 “CartItem ↔ Cart”의 한쪽만 세팅하면 충분 (양방향 연결은 이미 Cart쪽에서 한 번에 처리)
}

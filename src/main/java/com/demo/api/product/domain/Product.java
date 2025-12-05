package com.demo.api.product.domain;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;

// 행위 중심 설계 : 엔티티가 스스로 상태를 변경하고 비즈니스 규칙을 내장
// ( = 객체(엔티티)가 데이터 + 그 데이터를 다루는 행위(메서드)를 함께 가지고 있어야 함)
@Entity
@Table(name="products")
@Getter
@NoArgsConstructor(access = lombok.AccessLevel.PROTECTED)
@SQLDelete(sql = "UPDATE products SET deleted = true WHERE id = ?")
// 데이터베이스의 products 테이블에 행은 남아 있고, deleted 컬럼의 값이 true로 바뀜
// 실제 데이터는 보존되지만, "삭제된 것처럼" 취급할 수 있음(논리적 삭제)
@Where(clause = "deleted = false")
// 모든 기본 조회 쿼리(findAll, findById등)에 WHERE deleted = false 조건을 자동으로 추가하도록 만듬
// = 삭제(숨김) 처리된 데이터(deleted = true)는 기본적으로 모든 조회 결과에서 자동으로 제외됨
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable=false, length=200)
    private String name;

    @Column(nullable = false)
    private int price;

    @Column(nullable = false)
    private int stock;

    @Column(length = 2000)
    private String description;

    @Column(length = 500)
    private String thumbnailUrl;

    // 콤마로 구분한 이미지 URL들
    private String imageUrls;

    @Version
    private Long version;

    @Column(nullable = false)
    private boolean deleted = false;

    // Product클래스 안의 "생성자" 정의(이 Product 객체가 만들어질 때 어떤 데이터를 받아야 하는지를 정의 한 것)
    // private라서 외부에서는 new Product()를 직접 못 씀. 오직 클래스 내부에서만 이 생성자를 호출 가능
    private Product(String name, int price, int stock,
                    String description, String thumbnailUrl, String imageUrls) {
        validatePrice(price);
        validateStock(stock);
        this.name = validatedName(name);
        this.price = price;
        this.stock = stock;
        this.description = description;
        this.thumbnailUrl = thumbnailUrl;
        this.imageUrls = imageUrls;
        this.deleted = false;
    }
    // create() 메서드를 부르면 Product 객체를 만들어 줌
    // create() 메서드는 객체의 필드(name,price,inStock 등)를 한꺼번에 설정하고, 잘못된 상태로 부분 변경되지 않도록 막기 위한 장치
    public static Product create(String name, int price, int stock,
                                 String description, String thumbnailUrl, String imageUrls) {
        return new Product(name, price, stock, description, thumbnailUrl, imageUrls);
    }

    /** 호환용 — 재고가 1 이상이면 true */
    public boolean isInStock() {
        return stock > 0;
    }

    /** 가격 변경 */
    public void changePrice(int newPrice) {
        validatePrice(newPrice);
        this.price = newPrice;
    }

    /** 재고 변경(절대값) */
    public void changeStock(int newStock) {
        validateStock(newStock);
        this.stock = newStock;
    }

    /** 재고 증가 */
    public void increaseStock(int delta) {
        if (delta <= 0) throw new IllegalArgumentException("증가 수량은 1 이상이어야 합니다.");
        this.stock += delta;
    }

    /** 재고 감소 */
    public void decreaseStock(int delta) {
        if (delta <= 0) throw new IllegalArgumentException("감소 수량은 1 이상이어야 합니다.");
        if (this.stock - delta < 0) throw new IllegalArgumentException("재고 부족으로 처리할 수 없습니다.");
        this.stock -= delta;
    }

    /** 기본 필드 일괄 변경: 이름/설명/썸네일/이미지들 */
    public void changeBasic(String name, String description, String thumbnailUrl, String imageUrls) {
        // 이름은 필수 + 공백 제거
        this.name = validatedName(name);
        // 나머지는 정책에 맞춰 그대로 대입 (길이 제한은 @Column으로 보장)
        this.description = description;
        this.thumbnailUrl = thumbnailUrl;
        this.imageUrls = imageUrls;
    }

    /** 이름만 변경 (필요 시 개별 변경도 제공) */
    public void changeName(String name) {
        this.name = validatedName(name);
    }

    public void changeDescription(String description) {
        this.description = description;
    }

    public void changeThumbnailUrl(String thumbnailUrl) {
        this.thumbnailUrl = thumbnailUrl;
    }

    public void changeImageUrls(String imageUrls) {
        this.imageUrls = imageUrls;
    }

    /** 소프트 삭제(숨김) */
    public void markDeleted() { this.deleted = true; }

    /** 숨김 해제(복구) — 필요 시 사용 */
    public void restore() { this.deleted = false; }

    // ---- 내부 검증 로직 ----------------------------------------------------

    private static String validatedName(String name) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("상품명은 필수입니다.");
        String trimmed = name.trim();
        if (trimmed.length() > 200) throw new IllegalArgumentException("상품명은 최대 200자입니다.");
        return trimmed;
    }

    private static void validatePrice(int price) {
        if (price < 0) throw new IllegalArgumentException("가격은 0 이상이어야 합니다.");
    }

    private static void validateStock(int stock) {
        if (stock < 0) throw new IllegalArgumentException("재고는 0 이상이어야 합니다.");
    }
}

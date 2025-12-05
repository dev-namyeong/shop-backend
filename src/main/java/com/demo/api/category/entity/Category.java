package com.demo.api.category.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
public class Category {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 카테고리명 */
    @Column(nullable = false, length = 100)
    private String name;

    /** 정렬 순서 */
    @Column(nullable = false)
    private int sortOrder;

    /** 사용 여부 (삭제 대신 플래그로 관리) */
    @Column(nullable = false)
    private boolean useYn;

    /** 계층(depth) – 0: 루트, 1: 1단계, 2: 2단계 ... */
    @Column(nullable = false)
    private int depth;

    /** 부모 카테고리 (루트는 null) */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_id")
    private Category parent; // 이 카테고리는 부모 카테고리의 객체 전체를 참조
    // = 부모 아이디(Long)만 들고 있는 게 아니라 부모 카테고리의 모든 속성에 접근 할 수 있다.
    // ex : Category men = new Category(2, "남성의류", 2, fashion)
    // fashion 이 들어가는 자리가 private Category parent 필드에 해당 (이미 만들어진 부모 Category가 들어감)
    // 즉, men 객체를 만드 때 네 번째 인자는 parent 필드로 매핑되는 값이고, 그 값이 fashion 객체(부모 카테고리)가 됨
    // parent에 객체를 세팅해두면 save 시점에 JPA가 parent.id를 읽어서 parent_id FK 컬럼에 자동 저장

    /** 자식 카테고리 */
    @OneToMany(mappedBy = "parent")
    @OrderBy("sortOrder ASC")
    @Builder.Default
    private List<Category> children = new ArrayList<>();
    // children 타입이 List<Category>인 이유는 한 부모 카테고리 아래에는 여러 개의 자식 카테고리가 존재할 수 있기 때문
    // children 리스트는 실제로 DB에 컬럼이 존재하지 않음. DB 테이블에 있는 parent_id 컬럼을 이용해 해당 부모의 자식들을 조회해서 리스트로 구성

    /** ====== 비즈니스 메서드 ====== */

    public void changeBasicInfo(String name, int sortOrder, boolean useYn) {
        this.name = name;
        this.sortOrder = sortOrder;
        this.useYn = useYn;
    }

    public void changeParent(Category newParent) {
        this.parent = newParent;
        this.depth = (newParent == null) ? 0 : newParent.depth + 1;
    }

    public void disable() {
        this.useYn = false;
    }
}

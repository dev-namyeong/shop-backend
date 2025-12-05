package com.demo.api.product.repository;

import com.demo.api.product.domain.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long> {

    /** 기본 사용자 검색 (숨김 제외 - @Where 적용) */
    Page<Product> findByNameContainingIgnoreCase(String q, Pageable pageable);

    /** 관리자 전용: 숨김 포함 전체 조회 (nativeQuery로 @Where 무시) */
    @Query(
            value = "SELECT * FROM products",
            countQuery = "SELECT COUNT(*) FROM products",
            nativeQuery = true
    )
    Page<Product> findAllIncludingDeleted(Pageable pageable);

    /** 관리자 전용: 숨김 포함 단건 조회 (복구/완전 삭제 전 확인용) */
    @Query(
            value = "SELECT * FROM products WHERE id = :id",
            nativeQuery = true
    )
    Optional<Product> findByIdIncludingDeleted(@Param("id") Long id);

    /** ✅ 관리자 전용: 진짜 DB에서 완전 삭제 (소프트 삭제 우회) */
    @Modifying
    @Query(
            value = "DELETE FROM products WHERE id = :id",
            nativeQuery = true
    )
    void hardDeleteById(@Param("id") Long id);
}

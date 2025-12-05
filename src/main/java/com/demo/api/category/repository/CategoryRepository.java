package com.demo.api.category.repository;

import com.demo.api.category.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CategoryRepository extends JpaRepository<Category, Long> {

    /** 루트 카테고리들 (parent == null) */
    List<Category> findByParentIsNullOrderBySortOrderAsc();

    /** 특정 부모의 자식들 */
    List<Category> findByParentIdOrderBySortOrderAsc(Long parentId);

    /** 전체 리스트 (관리자 화면용) */
    List<Category> findAllByOrderByDepthAscSortOrderAsc();
}

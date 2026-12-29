package com.example.yaho.application.menu;

import com.example.yaho.configuration.enumCode.model.menu.EnumMenuCategoryTag;
import com.example.yaho.configuration.enumCode.model.menu.EnumMenuStatus;
import com.example.yaho.entity.menu.Menu;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface MenuRepository extends JpaRepository<Menu, Long> {

    @Query("""
            SELECT m FROM Menu m
            WHERE m.store.storeId = :storeId
              AND m.status IN :statuses
            ORDER BY m.menuId ASC
            """)
    List<Menu> findAllByStoreIdAndStatusIn(
            @Param("storeId") Long storeId,
            @Param("statuses") Collection<EnumMenuStatus> statuses);

    @Query("""
            SELECT m FROM Menu m
            WHERE m.menuId = :menuId
              AND m.status IN :statuses
            """)
    Optional<Menu> findByMenuIdAndStatusIn(
            @Param("menuId") Long menuId,
            @Param("statuses") Collection<EnumMenuStatus> statuses);

    // 삭제 대상 조회 (카테고리/가게 소유 검증을 위해 함께 로딩)
    @Query("""
            SELECT m FROM Menu m
            JOIN FETCH m.store
            WHERE m.menuId IN :menuIds
              AND m.status <> :status
            """)
    List<Menu> findAllWithStoreByMenuIdInAndStatusNot(
            @Param("menuIds") Collection<Long> menuIds,
            @Param("status") EnumMenuStatus status);

    // 카테고리 삭제 시 연결 해제 대상 (이미 삭제 상태인 메뉴도 카테고리 FK를 가지고 있을 수 있음)
    List<Menu> findAllByMenuCategory_McIdIn(Collection<Long> mcIds);

    // 장바구니 추천: 카테고리 분류가 일치하는 메뉴를 카테고리 순서대로 조회
    @Query("""
            SELECT m FROM Menu m
            JOIN FETCH m.menuCategory c
            WHERE m.store.storeId = :storeId
              AND m.status = :status
              AND c.mcTag IN :tags
            ORDER BY c.sortOrder ASC, m.menuId ASC
            """)
    List<Menu> findAllByStoreIdAndStatusAndMcTagIn(
            @Param("storeId") Long storeId,
            @Param("status") EnumMenuStatus status,
            @Param("tags") Collection<EnumMenuCategoryTag> tags);
}

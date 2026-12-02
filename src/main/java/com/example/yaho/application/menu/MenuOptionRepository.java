package com.example.yaho.application.menu;

import com.example.yaho.configuration.enumCode.model.menu.EnumMenuStatus;
import com.example.yaho.entity.menu.MenuOption;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface MenuOptionRepository extends JpaRepository<MenuOption, Long> {

    @Query("""
            SELECT o FROM MenuOption o
            LEFT JOIN FETCH o.parent
            WHERE o.menuId = :menuId
              AND o.status <> :status
            ORDER BY o.moId ASC
            """)
    List<MenuOption> findAllWithParentByMenuIdAndStatusNot(
            @Param("menuId") Long menuId,
            @Param("status") EnumMenuStatus status);

    // 메뉴 삭제 시 하위 옵션 조회
    List<MenuOption> findAllByMenuIdInAndStatusNot(Collection<Long> menuIds, EnumMenuStatus status);

    // 옵션 삭제 대상 조회 (parent 여부 판단을 위해 parent 함께 로딩)
    @Query("""
            SELECT o FROM MenuOption o
            LEFT JOIN FETCH o.parent
            WHERE o.moId IN :moIds
              AND o.menuId = :menuId
              AND o.status <> :status
            """)
    List<MenuOption> findAllWithParentByMoIdInAndMenuIdAndStatusNot(
            @Param("moIds") Collection<Long> moIds,
            @Param("menuId") Long menuId,
            @Param("status") EnumMenuStatus status);

    // parent 삭제 시 child 조회
    List<MenuOption> findAllByParent_MoIdInAndStatusNot(Collection<Long> parentIds, EnumMenuStatus status);
}

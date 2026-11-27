package com.example.yaho.application.menu;

import com.example.yaho.entity.menu.MenuOption;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface MenuOptionRepository extends JpaRepository<MenuOption, Long> {

    @Query("""
            SELECT o FROM MenuOption o
            LEFT JOIN FETCH o.parent
            WHERE o.menuId = :menuId
            ORDER BY o.moId ASC
            """)
    List<MenuOption> findAllWithParentByMenuId(@Param("menuId") Long menuId);
}

package com.example.yaho.application.menu;

import com.example.yaho.entity.menu.Menu;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface MenuRepository extends JpaRepository<Menu, Long> {

    @Query("""
            SELECT m FROM Menu m
            WHERE m.menuCategory.store.storeId = :storeId
              AND m.isHide = false
            ORDER BY m.menuId ASC
            """)
    List<Menu> findVisibleByStoreId(@Param("storeId") Long storeId);

    @Query("SELECT m FROM Menu m WHERE m.menuCategory.store.storeId = :storeId ORDER BY m.menuId ASC")
    List<Menu> findAllByStoreId(@Param("storeId") Long storeId);

    @Query("""
            SELECT m FROM Menu m
            WHERE m.menuId = :menuId
              AND m.isHide = false
            """)
    Optional<Menu> findVisibleByMenuId(@Param("menuId") Long menuId);

    @Query("SELECT m FROM Menu m WHERE m.menuId = :menuId")
    Optional<Menu> findByMenuId(@Param("menuId") Long menuId);
}

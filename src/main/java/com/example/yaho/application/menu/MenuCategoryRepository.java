package com.example.yaho.application.menu;

import com.example.yaho.entity.menu.MenuCategory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MenuCategoryRepository extends JpaRepository<MenuCategory, Long> {

    List<MenuCategory> findAllByStore_StoreIdOrderBySortOrderAscMcIdAsc(Long storeId);

    Optional<MenuCategory> findByMcIdAndStore_StoreId(Long mcId, Long storeId);
}

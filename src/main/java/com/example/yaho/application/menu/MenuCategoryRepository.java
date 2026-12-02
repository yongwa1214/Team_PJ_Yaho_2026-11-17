package com.example.yaho.application.menu;

import com.example.yaho.entity.menu.MenuCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface MenuCategoryRepository extends JpaRepository<MenuCategory, Long> {

    List<MenuCategory> findAllByStore_StoreIdOrderBySortOrderAscMcIdAsc(Long storeId);

    Optional<MenuCategory> findByMcIdAndStore_StoreId(Long mcId, Long storeId);

    List<MenuCategory> findAllByMcIdInAndStore_StoreId(Collection<Long> mcIds, Long storeId);

    @Query("SELECT MAX(category.sortOrder) FROM MenuCategory category WHERE category.store.storeId = :storeId")
    Integer findMaxSortOrderByStoreId(@Param("storeId") Long storeId);
}

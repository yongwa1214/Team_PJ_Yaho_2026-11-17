package com.example.yaho.application.store;

import com.example.yaho.entity.store.Store;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface StoreRepository extends JpaRepository<Store, Long> {

    Optional<Store> findByUser_UserId(Long userId);

    boolean existsByStoreIdAndUser_UserId(Long storeId, Long userId);
}

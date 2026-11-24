package com.example.yaho.application.favorite;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class FavoriteService {

    private final FavoriteMapper favoriteMapper;

    // 즐겨찾기 등록 및 해제
    @Transactional
    public boolean toggleFavorite(Long userId, Long storeId) {

        int count = favoriteMapper.existsFavorite(userId, storeId);

        if (count > 0) {
            favoriteMapper.deleteFavorite(userId, storeId);
            return false;
        }

        favoriteMapper.insertFavorite(userId, storeId);
        return true;
    }

    // 즐겨찾기 목록 조회
    public List<Map<String, Object>> getFavoriteList(Long userId) {
        return favoriteMapper.getFavoriteList(userId);
    }

    // 즐겨찾기 삭제
    @Transactional
    public int deleteFavorite(Long userId, Long storeId) {
        return favoriteMapper.deleteFavorite(userId, storeId);
    }
}
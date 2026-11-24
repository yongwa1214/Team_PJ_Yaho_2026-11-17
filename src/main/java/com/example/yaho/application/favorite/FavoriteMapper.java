package com.example.yaho.application.favorite;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

@Mapper
public interface FavoriteMapper {

    // 즐겨찾기 등록 여부 확인
    int existsFavorite(
            @Param("userId") Long userId,
            @Param("storeId") Long storeId
    );

    // 즐겨찾기 등록
    int insertFavorite(
            @Param("userId") Long userId,
            @Param("storeId") Long storeId
    );

    // 즐겨찾기 삭제
    int deleteFavorite(
            @Param("userId") Long userId,
            @Param("storeId") Long storeId
    );

    // 로그인한 사용자의 즐겨찾기 목록 조회
    List<Map<String, Object>> getFavoriteList(
            @Param("userId") Long userId
    );

}
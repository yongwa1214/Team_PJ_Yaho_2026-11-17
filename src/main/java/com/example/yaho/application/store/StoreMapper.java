package com.example.yaho.application.store;

import com.example.yaho.application.store.model.GetStoreSearchReq;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;
import java.util.Map;

@Mapper
public interface StoreMapper {

    // 음식점 카테고리 조회
    List<String> getCategories();

    // 음식점 검색
    List<Map<String, Object>> searchStores(GetStoreSearchReq req);

}
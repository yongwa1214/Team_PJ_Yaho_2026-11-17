package com.example.yaho.application.store.model;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class GetStoreSearchReq {

    // 페이지 번호
    private Integer page = 1;

    // 페이지당 조회 개수
    private Integer size = 10;

    // 검색어
    private String keyword;

    // 음식점 카테고리
    private String category;

    // 정렬 기준 (name, review, score)
    private String sort = "name";

}
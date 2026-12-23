package com.example.yaho.application.order.model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// 사장의 가게 주문 목록 조회 요청 (쿼리스트링)
@Getter
@Setter
@NoArgsConstructor
public class OrderStoreGetReq {

    // 생략하면 첫 페이지
    private Integer page;

    // 생략하면 전체. 값은 "주문접수", "조리중", "완료", "취소" (한글 라벨)
    private String orderStatus;
}

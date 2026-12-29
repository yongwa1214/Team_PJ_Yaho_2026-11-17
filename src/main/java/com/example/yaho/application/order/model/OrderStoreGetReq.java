package com.example.yaho.application.order.model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.util.List;

// 사장의 가게 주문 목록 조회 요청 (쿼리스트링)
@Getter
@Setter
@NoArgsConstructor
public class OrderStoreGetReq {

    // 생략하면 첫 페이지
    private Integer page;

    // 생략하면 전체. 값은 "주문접수", "조리중", "배달중", "완료", "취소" (한글 라벨). 여러 개를 보낼 수 있다.
    private List<String> orderStatus;

    // 주문 날짜 조건 (yyyy-MM-dd). 시작일과 종료일을 포함하며 각각 생략할 수 있다.
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate startDate;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate endDate;
}

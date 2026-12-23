package com.example.yaho.application.order.model;

import lombok.Builder;
import lombok.Getter;

import java.util.List;

// 사장의 가게 주문 목록 응답
@Getter
@Builder
public class OrderStoreGetRes {
    private List<OrderStoreListDto> orders;
    private int page;
    private int size;
    private long totalElements;
    private int totalPages;
    private boolean hasNext;
}

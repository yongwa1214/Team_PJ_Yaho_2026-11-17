package com.example.yaho.application.order.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor
public class OrderPostRes {
    private Long orderId;
    // 메뉴 합계 + 배달비 (포인트 차감 전)
    private Integer totalPrice;
    private Integer pointAmount;
    // 실제 결제할 금액 (totalPrice - pointAmount)
    private Integer paymentAmount;
}

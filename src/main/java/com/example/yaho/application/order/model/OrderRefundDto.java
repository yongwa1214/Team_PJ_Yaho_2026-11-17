package com.example.yaho.application.order.model;

import lombok.Builder;
import lombok.Getter;

// 취소한 주문의 환불 정보
@Getter
@Builder
public class OrderRefundDto {
    // PayPay로 환불한 금액. 결제 전에 취소했으면 0
    private Long refundAmount;
    // 돌려준 포인트
    private Integer returnedPointAmount;
}

package com.example.yaho.application.pay.paypay.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

// 결제 코드 생성 응답. 프론트는 url(웹) 또는 deeplink(앱)로 이동해 결제한다.
@Getter
@Builder
@AllArgsConstructor
public class PayPayPostRes {
    private Long orderId;
    private String merchantPaymentId;
    private String url;
    private String deeplink;
    // 코드 만료 시각 (epoch 초)
    private Long expiryDate;
}

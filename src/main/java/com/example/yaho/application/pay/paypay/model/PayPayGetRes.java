package com.example.yaho.application.pay.paypay.model;

import com.example.yaho.configuration.enumCode.model.order.EnumPaymentStatus;
import lombok.Builder;
import lombok.Getter;

// 결제 상태 조회 응답. 프론트가 결제 후 돌아와 완료 여부를 확인할 때 쓴다.
@Getter
@Builder
public class PayPayGetRes {
    private Long orderId;
    private EnumPaymentStatus paymentStatus;
}

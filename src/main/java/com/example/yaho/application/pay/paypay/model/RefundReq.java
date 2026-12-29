package com.example.yaho.application.pay.paypay.model;

// PayPay 환불 요청. requestedAt은 초 단위 epoch 시각이다.
public record RefundReq(
        String merchantRefundId
        ,String paymentId
        ,MoneyAmount amount
        ,long requestedAt
        ,String reason
) {
}

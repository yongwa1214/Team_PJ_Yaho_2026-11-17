package com.example.yaho.application.pay.paypay.model;

// PayPay 환불 응답. 환불은 PayPay에서 비동기로 처리된다.
public record RefundRes(
        ResultInfo resultInfo
        ,Data data
) {
    public record ResultInfo(String code, String message, String codeId) {
    }

    public record Data(
            String status
            ,String merchantRefundId
            ,String paymentId
    ) {
    }
}

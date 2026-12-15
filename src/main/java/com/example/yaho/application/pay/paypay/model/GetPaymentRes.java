package com.example.yaho.application.pay.paypay.model;

// PayPay 결제 상세 조회 응답
public record GetPaymentRes(
        ResultInfo resultInfo
        ,Data data
) {
    public record ResultInfo(String code, String message, String codeId) {
    }

    // paymentId는 결제 완료 후 생기는 PayPay 거래 ID다.
    public record Data(
            String status
            ,String paymentId
            ,String merchantPaymentId
    ) {
    }
}

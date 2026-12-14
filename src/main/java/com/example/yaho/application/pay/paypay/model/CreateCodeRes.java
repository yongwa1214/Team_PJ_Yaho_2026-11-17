package com.example.yaho.application.pay.paypay.model;

// PayPay 결제 코드 생성 응답
public record CreateCodeRes(
        ResultInfo resultInfo
        ,Data data
) {
    public record ResultInfo(String code, String message, String codeId) {
    }

    public record Data(
            String codeId
            ,String url
            ,String deeplink
            ,Long expiryDate
            ,String merchantPaymentId
            ,String status
    ) {
    }
}

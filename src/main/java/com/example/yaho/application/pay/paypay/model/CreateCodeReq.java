package com.example.yaho.application.pay.paypay.model;

import lombok.Builder;

@Builder
public record CreateCodeReq(
        String merchantPaymentId
        ,MoneyAmount amount
        ,String codeType
        ,String orderDescription
        ,String redirectUrl
        ,String redirectType

) {
}

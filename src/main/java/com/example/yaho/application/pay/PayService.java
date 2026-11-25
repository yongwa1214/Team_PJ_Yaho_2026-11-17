package com.example.yaho.application.pay;

import com.example.yaho.application.pay.model.CreatePayPayReq;
import com.example.yaho.application.pay.model.CreatePayPayRes;
import com.example.yaho.application.pay.model.PayReq;
import com.example.yaho.constants.pay.PayPayClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class PayService {

    private final PayPayClient payPayClient;


    public CreatePayPayRes createPayment(PayReq payReq) {

        log.info("출력", payReq);
        if (payReq.getAmount() == null || payReq.getAmount() <= 0) {
            throw new IllegalArgumentException("결제 금액은 1엔 이상이어야 합니다.");
        }

        // 금액
        CreatePayPayReq.Amount paymentAmount =
                new CreatePayPayReq.Amount();

        paymentAmount.setAmount(payReq.getAmount());
        paymentAmount.setCurrency("JPY");

        CreatePayPayReq request = CreatePayPayReq.builder()
                .merchantPaymentId( "YAHO_" + UUID.randomUUID()) // 고유 결제 ID
                .amount(paymentAmount) // 결제 금액
                .codeType("ORDER_QR") // 결제 코드 유형
                .orderDescription(payReq.getOrderDescription()) // 주문 설명
                .isAuthorization(false) // 즉시 결제 방식
                .redirectUrl(payReq.getRedirectUrl()) // 리다이렉트 url
                .redirectType("WEB_LINK") // URL 이동 방식
                .build();

        // PayPay API 호출
        return payPayClient.createCode(request);
    }
}
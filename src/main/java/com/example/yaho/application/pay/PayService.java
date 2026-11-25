package com.example.yaho.application.pay;

import com.example.yaho.application.pay.model.CreatePayPayReq;
import com.example.yaho.application.pay.model.CreatePayPayRes;
import com.example.yaho.constants.pay.PayPayClient;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class PayService {

    private final PayPayClient payPayClient;

    public PayService(PayPayClient payPayClient) {
        this.payPayClient = payPayClient;
    }

    public CreatePayPayRes createPayment(
            Integer amount,
            String orderDescription,
            String redirectUrl
    ) {

        if (amount == null || amount <= 0) {
            throw new IllegalArgumentException("결제 금액은 1엔 이상이어야 합니다.");
        }

        CreatePayPayReq request = new CreatePayPayReq();

        // 고유 결제 ID
        request.setMerchantPaymentId(
                "YAHO_" + UUID.randomUUID()
        );

        // 금액
        CreatePayPayReq.Amount paymentAmount =
                new CreatePayPayReq.Amount();

        paymentAmount.setAmount(amount);
        paymentAmount.setCurrency("JPY");

        request.setAmount(paymentAmount);

        // 결제 코드 유형
        request.setCodeType("ORDER_QR");

        // 주문 설명
        request.setOrderDescription(orderDescription);

        // 즉시 결제 방식
        request.setIsAuthorization(false);

        // 결제 완료 후 이동 URL
        request.setRedirectUrl(redirectUrl);

        // URL 이동 방식
        request.setRedirectType("WEB_LINK");

        // PayPay API 호출
        return payPayClient.createCode(request);
    }
}
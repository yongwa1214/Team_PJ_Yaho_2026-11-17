package com.example.yaho.application.pay.paypay.model;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;

// 결제 코드 생성 요청. 주문 ID는 경로로 받고, 금액은 서버가 주문에서 계산하므로 받지 않는다.
@Getter
@NoArgsConstructor
public class PayPayPostReq {

    // 결제 완료 후 PayPay가 돌려보낼 프론트 주소
    @NotBlank(message = "결제 후 이동할 주소는 필수입니다.")
    private String redirectUrl;
}

package com.example.yaho.application.pay.paypay.model;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;

// 결제 코드 생성 요청. 금액은 서버가 주문에서 계산하고, 돌아올 주소는 서버 설정을 쓰므로 받지 않는다.
@Getter
@NoArgsConstructor
public class PayPayPostReq {

    @NotNull(message = "주문 ID는 필수입니다.")
    private Long orderId;
}

package com.example.yaho.application.order.model;

import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;

// 유저의 주문 취소 요청. 본문 자체를 생략할 수 있다.
@Getter
@NoArgsConstructor
public class OrderCancelPatchReq {

    @Size(max = 100, message = "취소 사유는 100자까지 입력할 수 있습니다.")
    private String cancelReason;
}

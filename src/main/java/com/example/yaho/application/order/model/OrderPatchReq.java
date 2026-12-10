package com.example.yaho.application.order.model;

import com.example.yaho.configuration.enumCode.model.order.EnumOrderStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;

// 사장의 주문 상태 변경 요청
@Getter
@NoArgsConstructor
public class OrderPatchReq {

    // JSON에는 "조리중", "완료"로 전달한다.
    @NotNull(message = "주문 상태는 필수입니다.")
    private EnumOrderStatus orderStatus;
}

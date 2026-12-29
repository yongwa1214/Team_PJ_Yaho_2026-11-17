package com.example.yaho.application.order.model;

import com.example.yaho.configuration.enumCode.model.order.EnumOrderStatus;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;

// 사장의 주문 상태 변경 요청
@Getter
@NoArgsConstructor
public class OrderPatchReq {

    // JSON에는 "조리중", "완료"로 전달한다.
    @NotNull(message = "주문 상태는 필수입니다.")
    private EnumOrderStatus orderStatus;

    // 예상 소요 시간(분). 조리중으로 바꿀 때만 사용하며 생략할 수 있다.
    @Positive(message = "예상 소요 시간은 1분 이상이어야 합니다.")
    @Max(value = 600, message = "예상 소요 시간은 600분까지 입력할 수 있습니다.")
    private Integer estimatedMinutes;

    // 주문 거절 사유. 취소로 바꿀 때만 사용하며 생략할 수 있다.
    @Size(max = 100, message = "취소 사유는 100자까지 입력할 수 있습니다.")
    private String cancelReason;
}

package com.example.yaho.application.sse.model;

import com.example.yaho.configuration.enumCode.model.order.EnumCanceledBy;
import com.example.yaho.configuration.enumCode.model.order.EnumOrderStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SseNotificationDto {
    private Long storeId;
    private Long userId;
    private Long orderId;
    // 이벤트 시점의 주문 상태 (JSON에서는 한글 라벨)
    private EnumOrderStatus orderStatus;
    // 프론트가 목록에 바로 추가할 수 있는 주문 요약
    private Integer totalPrice;
    private String firstMenuName;
    private Integer menuCount;
    private LocalDateTime createdAt;
    // 취소 알림에만 값이 있다.
    private EnumCanceledBy canceledBy;
    private String cancelReason;
}

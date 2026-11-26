package com.example.yaho.application.sse.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SseNotificationDto {
    private Long storeId;
    private Long userId;
    private Long orderId;
}

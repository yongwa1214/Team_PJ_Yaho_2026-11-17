package com.example.yaho.application.sse.model;

import com.example.yaho.configuration.enumCode.model.sse.SseEventType;
import com.example.yaho.configuration.enumCode.model.user.EnumUserRole;

// 트랜잭션 커밋 후 SSE로 보낼 주문 알림 (컨트롤러 밖의 중간 과정 객체)
public record SseOrderEvent(EnumUserRole recipientType, SseEventType eventType, SseNotificationDto data) {
}

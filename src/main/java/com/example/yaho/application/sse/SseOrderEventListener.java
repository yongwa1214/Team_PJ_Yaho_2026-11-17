package com.example.yaho.application.sse;

import com.example.yaho.application.sse.model.SseOrderEvent;
import com.example.yaho.configuration.enumCode.model.sse.SseEventType;
import com.example.yaho.configuration.enumCode.model.user.EnumUserRole;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

// 주문 상태 변경이 커밋된 뒤에만 SSE를 보낸다. 롤백되면 알림도 가지 않는다.
@Slf4j
@Component
@RequiredArgsConstructor
public class SseOrderEventListener {

    private final SseService sseService;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handle(SseOrderEvent event) {
        try {
            sseService.sendNotification(event.recipientType(), event.eventType(), event.data());

            // 조리가 완료되면 유저에게 알린 뒤 유저의 연결을 끊는다.
            if (EnumUserRole.USER.equals(event.recipientType())
                    && SseEventType.ORDER_COMPLETED.equals(event.eventType())) {
                sseService.disconnect(EnumUserRole.USER, event.data().getUserId());
            }
        } catch (Exception e) {
            // 알림 실패가 이미 커밋된 주문 처리에 영향을 주지 않도록 로그만 남긴다.
            log.error("주문 SSE 알림 전송 실패 event={}, orderId={}"
                    , event.eventType(), event.data().getOrderId(), e);
        }
    }
}

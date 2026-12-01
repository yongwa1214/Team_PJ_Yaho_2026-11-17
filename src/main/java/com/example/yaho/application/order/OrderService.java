package com.example.yaho.application.order;

import com.example.yaho.application.order.model.OrderReq;
import com.example.yaho.application.sse.SseService;
import com.example.yaho.application.sse.model.SseNotificationDto;
import com.example.yaho.configuration.enumCode.model.sse.SseEventType;
import com.example.yaho.configuration.enumCode.model.user.EnumUserRole;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderMapper orderMapper;
    private final SseService sseService;

    public Long insertOrder(OrderReq req) {

        // 주문 등록 및 주문 ID 반환
        Long orderId = orderMapper.insertOrder(req);

        // 가게 사장에게 신규 주문 알림
        sseService.sendNotification(
                EnumUserRole.OWNER,
                SseEventType.NEW_ORDER,
                SseNotificationDto.builder()
                        .orderId(orderId)
                        .storeId(req.getStoreId())
                        .userId(req.getUserId())
                        .build()
        );

        return orderId;
    }
}
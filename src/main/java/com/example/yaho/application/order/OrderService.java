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
        Long orderId = orderMapper.insertOrder(req);

            sseService.sendNotification(
                    EnumUserRole.OWNER,
                    SseEventType.NEW_ORDER,
                    SseNotificationDto.builder()
                            .orderId(orderId)
                            .storeId(req.getUserId())
                            .userId(req.getUserId())
                            .build()

            );

        return 1L;
    }
}

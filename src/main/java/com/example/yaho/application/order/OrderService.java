package com.example.yaho.application.order;

import com.example.yaho.application.sse.SseService;
import com.example.yaho.configuration.enumCode.model.sse.SseEventType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderMapper orderMapper;
    private final SseService sseService;


    public Long insertOrder(OrderReq req) {
        Long orderId = orderMapper.insertOrder(req);

            sseService.sendNotification(
                    SseService.RecipientType.STORE,
                    req.getStoreId(),
                    SseEventType.NEW_ORDER,
                    orderId
            );

        return orderId;
    }
}

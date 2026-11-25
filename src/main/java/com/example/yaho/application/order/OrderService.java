package com.example.yaho.application.order;

import com.example.yaho.application.sse.SseService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderMapper orderMapper;
    private final SseService sseService;


    public int insertOrder(OrderReq req) {
        int result = orderMapper.insertOrder(req);
        if (result > 0) {
            Map<String, Object> notification = new HashMap<>();
            notification.put("storeId", req.getStoreId());
            notification.put("userId", req.getUserId());
            notification.put("storeName", req.getStoreName());
            notification.put("totalPrice", req.getTotalPrice());
            notification.put("fulfillmentType", req.getFulfillmentType());
            notification.put("storeRequest", req.getStoreRequest());
            sseService.sendNotification(
                    SseService.RecipientType.STORE,
                    req.getStoreId(),
                    "new-order",
                    notification
            );
        }
        return result;
    }
}

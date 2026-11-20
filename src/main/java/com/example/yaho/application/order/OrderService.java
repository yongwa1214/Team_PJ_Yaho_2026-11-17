package com.example.yaho.application.order;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderMapper orderMapper;


    public int insertOrder(OrderReq req) {
        return orderMapper.insertOrder(req);
    }
}
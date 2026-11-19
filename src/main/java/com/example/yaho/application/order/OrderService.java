package com.example.yaho.application.order;

import org.springframework.stereotype.Service;

@Service
public class OrderService {

    private final OrderMapper orderMapper;

    public OrderService(OrderMapper orderMapper) {
        this.orderMapper = orderMapper;
    }

    public int insertOrder(OrderReq req) {
        return orderMapper.insertOrder(req);
    }
}
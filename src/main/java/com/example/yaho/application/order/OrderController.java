package com.example.yaho.application.order;

import com.example.yaho.application.order.model.OrderReq;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@RestController
@RequiredArgsConstructor
@RequestMapping("/order")
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    public ResponseEntity<?> insertOrder(@RequestBody OrderReq req) {
        Long result = orderService.insertOrder(req);
        return ResponseEntity.ok(result);
    }

}
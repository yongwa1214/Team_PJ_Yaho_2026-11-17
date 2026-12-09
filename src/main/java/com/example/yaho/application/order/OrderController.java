package com.example.yaho.application.order;

import com.example.yaho.application.order.model.OrderDetailGetRes;
import com.example.yaho.application.order.model.OrderGetRes;
import com.example.yaho.application.order.model.OrderPostReq;
import com.example.yaho.application.order.model.OrderPostRes;
import com.example.yaho.configuration.jwt.JwtUserDetails;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/order")
public class OrderController {

    private final OrderService orderService;

    // 내 주문 목록. page는 startIndex부터 시작하며 생략하면 첫 페이지다.
    @GetMapping
    public ResponseEntity<OrderGetRes> getOrders(@RequestParam(required = false) Integer page
                                               , @AuthenticationPrincipal JwtUserDetails jwtUserDetails) {
        return ResponseEntity.ok(orderService.getOrders(page, jwtUserDetails));
    }

    // 내 주문 상세. 다른 사용자의 주문이면 404로 응답한다.
    @GetMapping("/{orderId}")
    public ResponseEntity<OrderDetailGetRes> getOrderDetail(@PathVariable Long orderId
                                                          , @AuthenticationPrincipal JwtUserDetails jwtUserDetails) {
        return ResponseEntity.ok(orderService.getOrderDetail(orderId, jwtUserDetails));
    }


    // 주문 insert
    @PostMapping
    public ResponseEntity<OrderPostRes> postOrder(@RequestBody @Valid OrderPostReq req
                                                , @AuthenticationPrincipal JwtUserDetails jwtUserDetails) {
        return ResponseEntity.ok(orderService.postOrder(req, jwtUserDetails));
    }
}

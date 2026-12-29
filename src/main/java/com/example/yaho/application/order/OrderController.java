package com.example.yaho.application.order;

import com.example.yaho.application.order.model.OrderCancelPatchReq;
import com.example.yaho.application.order.model.OrderDetailGetRes;
import com.example.yaho.application.order.model.OrderGetRes;
import com.example.yaho.application.order.model.OrderPatchReq;
import com.example.yaho.application.order.model.OrderPatchRes;
import com.example.yaho.application.order.model.OrderPostReq;
import com.example.yaho.application.order.model.OrderPostRes;
import com.example.yaho.application.order.model.OrderStoreGetReq;
import com.example.yaho.application.order.model.OrderStoreGetRes;
import com.example.yaho.configuration.jwt.JwtUserDetails;
import com.example.yaho.swagger.docs.OrderDocs;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/order")
public class OrderController implements OrderDocs {

    private final OrderService orderService;

    // 내 주문 목록. page는 startIndex부터 시작하며 생략하면 첫 페이지다.
    @GetMapping
    public ResponseEntity<OrderGetRes> getOrders(@RequestParam(required = false) Integer page
                                               , @RequestParam(required = false) String month
                                               , @AuthenticationPrincipal JwtUserDetails jwtUserDetails) {
        return ResponseEntity.ok(orderService.getOrders(page, month, jwtUserDetails));
    }

    // 내 주문 상세. 다른 사용자의 주문이면 404로 응답한다.
    @GetMapping("/{orderId}")
    public ResponseEntity<OrderDetailGetRes> getOrderDetail(@PathVariable Long orderId
                                                          , @AuthenticationPrincipal JwtUserDetails jwtUserDetails) {
        return ResponseEntity.ok(orderService.getOrderDetail(orderId, jwtUserDetails));
    }


    // 사장의 가게 주문 상세. 다른 가게의 주문이면 404로 응답한다.
    @GetMapping("/store/{orderId}")
    public ResponseEntity<OrderDetailGetRes> getStoreOrderDetail(@PathVariable Long orderId
                                                               , @AuthenticationPrincipal JwtUserDetails jwtUserDetails) {
        return ResponseEntity.ok(orderService.getStoreOrderDetail(orderId, jwtUserDetails));
    }

    // 사장의 가게 주문 목록. 가게는 로그인한 사장의 토큰으로 찾는다.
    // 결제가 완료된 주문만 최신순으로 내려주며, orderStatus(한글 라벨)로 거를 수 있다.
    @GetMapping("/store")
    public ResponseEntity<OrderStoreGetRes> getStoreOrders(@ModelAttribute OrderStoreGetReq req
                                                         , @AuthenticationPrincipal JwtUserDetails jwtUserDetails) {
        return ResponseEntity.ok(orderService.getStoreOrders(req, jwtUserDetails));
    }

    // 주문 insert
    @PostMapping
    public ResponseEntity<OrderPostRes> postOrder(@RequestBody @Valid OrderPostReq req
                                                , @AuthenticationPrincipal JwtUserDetails jwtUserDetails) {
        return ResponseEntity.ok(orderService.postOrder(req, jwtUserDetails));
    }

    // 유저의 주문 취소. 주문접수 상태에서만 가능하다.
    @PatchMapping("/{orderId}/cancel")
    public ResponseEntity<OrderPatchRes> cancelOrder(@PathVariable Long orderId
                                                   , @RequestBody(required = false) @Valid OrderCancelPatchReq req
                                                   , @AuthenticationPrincipal JwtUserDetails jwtUserDetails) {
        return ResponseEntity.ok(orderService.cancelOrder(orderId, req, jwtUserDetails));
    }

    // 사장의 주문 상태 변경. 조리중·완료만 가능하다.
    @PatchMapping("/{orderId}/status")
    public ResponseEntity<OrderPatchRes> patchOrderStatus(@PathVariable Long orderId
                                                        , @RequestBody @Valid OrderPatchReq req
                                                        , @AuthenticationPrincipal JwtUserDetails jwtUserDetails) {
        return ResponseEntity.ok(orderService.patchOrderStatus(orderId, req, jwtUserDetails));
    }
}

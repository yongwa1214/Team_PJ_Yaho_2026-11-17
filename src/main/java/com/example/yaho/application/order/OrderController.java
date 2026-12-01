
package com.example.yaho.application.order;

import com.example.yaho.application.order.model.OrderReq;
import com.example.yaho.configuration.jwt.JwtUserDetails;
import com.example.yaho.configuration.enumCode.model.user.EnumUserRole;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/order")
public class OrderController {

    private final OrderService orderService;

    // 주문 등록 (로그인 필수)
    @PostMapping
    public ResponseEntity<?> insertOrder(
            @RequestBody OrderReq req,
            @AuthenticationPrincipal JwtUserDetails jwtUserDetails) {

        // 로그인 확인
        if (jwtUserDetails == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        // 일반 사용자만 주문 가능
        if (jwtUserDetails.getRole() != EnumUserRole.USER) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        // JWT에서 로그인한 사용자 ID 설정
        req.setUserId(jwtUserDetails.getUserId());

        // 주문 등록
        Long result = orderService.insertOrder(req);

        return ResponseEntity.ok(result);
    }
}

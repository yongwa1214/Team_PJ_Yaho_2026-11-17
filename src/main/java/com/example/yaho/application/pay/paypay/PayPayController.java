package com.example.yaho.application.pay.paypay;

import com.example.yaho.application.pay.paypay.model.PayPayGetRes;
import com.example.yaho.application.pay.paypay.model.PayPayPostReq;
import com.example.yaho.application.pay.paypay.model.PayPayPostRes;
import com.example.yaho.configuration.jwt.JwtUserDetails;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/paypay")
public class PayPayController {

    private final PayPayService payPayService;

    // 주문의 PayPay 결제 코드를 생성한다. 금액은 주문에서 서버가 계산하며, 결제 실패 시 같은 주문으로 다시 호출할 수 있다.
    @PostMapping("/{orderId}")
    public ResponseEntity<PayPayPostRes> postPayment(@PathVariable Long orderId
                                                   , @RequestBody @Valid PayPayPostReq req
                                                   , @AuthenticationPrincipal JwtUserDetails jwtUserDetails) {
        return ResponseEntity.ok(payPayService.postPayment(orderId, req, jwtUserDetails));
    }

    // 주문의 결제 상태를 조회한다. 결제 후 돌아온 프론트가 완료 여부를 확인할 때 호출한다.
    @GetMapping("/{orderId}")
    public ResponseEntity<PayPayGetRes> getPayment(@PathVariable Long orderId
                                                 , @AuthenticationPrincipal JwtUserDetails jwtUserDetails) {
        return ResponseEntity.ok(payPayService.getPayment(orderId, jwtUserDetails));
    }
}

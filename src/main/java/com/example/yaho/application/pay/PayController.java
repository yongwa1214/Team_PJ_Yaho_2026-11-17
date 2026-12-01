package com.example.yaho.application.pay;

import com.example.yaho.application.pay.model.PayReq;
import com.example.yaho.application.pay.model.CreatePayPayRes;
import com.example.yaho.configuration.jwt.JwtUserDetails;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/pay")
@RequiredArgsConstructor
public class PayController {

    private final PayService payService;

    // PayPay 결제 생성 (로그인 필수)
    @PostMapping("/paypay")
    public ResponseEntity<?> createPayPayPayment(
            @Valid @RequestBody PayReq request,
            @AuthenticationPrincipal JwtUserDetails jwtUserDetails) {

        // 로그인 확인
        if (jwtUserDetails == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        CreatePayPayRes result = payService.createPayment(request);

        return ResponseEntity.ok(result);
    }
}
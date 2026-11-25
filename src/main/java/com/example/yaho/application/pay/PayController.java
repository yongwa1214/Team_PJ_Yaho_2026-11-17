package com.example.yaho.application.pay;

import com.example.yaho.application.pay.model.PayReq;
import com.example.yaho.application.pay.model.CreatePayPayRes;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/pay")
public class PayController {

    private final PayService payService;

    public PayController(PayService payService) {
        this.payService = payService;
    }

    @PostMapping("/paypay")
    public CreatePayPayRes createPayPayPayment(
            @Valid @RequestBody PayReq request
    ) {

        return payService.createPayment(
                request.getAmount(),
                request.getOrderDescription(),
                request.getRedirectUrl()
        );
    }
}
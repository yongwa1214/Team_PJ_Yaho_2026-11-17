package com.example.yaho.application.pay.paypay;

import com.example.yaho.application.pay.paypay.model.CreateCodeReq;
import com.example.yaho.application.pay.paypay.model.CreateCodeRes;
import com.example.yaho.application.pay.paypay.model.GetPaymentRes;
import com.example.yaho.application.pay.paypay.model.RefundReq;
import com.example.yaho.application.pay.paypay.model.RefundRes;
import com.example.yaho.configuration.feignclient.PayPayClientConfiguration;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "PayPayApi"
        , url = "${constants.pay.paypay.base-url}"
        , configuration = { PayPayClientConfiguration.class })
public interface PayPayFeignController {

    // 서명 대상 경로가 실제 전송 경로와 같도록 맨 앞에 /를 붙인다.
    @PostMapping(value = "/v2/codes")
    CreateCodeRes createCode(@RequestBody CreateCodeReq request);

    @GetMapping(value = "/v2/codes/payments/{merchantPaymentId}")
    GetPaymentRes getPayment(@PathVariable("merchantPaymentId") String merchantPaymentId);

    @PostMapping(value = "/v2/refunds")
    RefundRes refund(@RequestBody RefundReq request);
}

package com.example.yaho.constants.pay;

import com.example.yaho.application.pay.model.CreatePayPayReq;
import com.example.yaho.application.pay.model.CreatePayPayRes;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(
        name = "payPayClient",
        url = "https://apigw.sandbox.paypay.ne.jp",
        configuration = PayPayFeignConfig.class
)
public interface PayPayClient {

    @PostMapping("/v2/codes")
    CreatePayPayRes createCode(
            @RequestBody CreatePayPayReq request
    );
}
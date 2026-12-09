package com.example.yaho.application.pay.paypay;

import com.example.yaho.application.pay.paypay.model.CreateCodeReq;
import com.example.yaho.configuration.feignclient.PayPayClientConfiguration;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "PayPayApi"
        , url = "${constants.pay.paypay.base-url}"
        , configuration = { PayPayClientConfiguration.class })
public interface PayPayFeignController {

    @PostMapping(value = "v2/codes")
    String createCode(@RequestBody CreateCodeReq request);


}

package com.example.yaho.application.pay.paypay;

import com.example.yaho.application.pay.paypay.model.CreateCodeReq;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "kakaoPayApi"
        , url = "${constants.pay.kakao.base-url}"
        , configuration = { PayPayFeignController.class })
public interface PayPayFeignController {

    @PostMapping(value = "v2/codes")
    String createCode(@RequestBody CreateCodeReq request);


}

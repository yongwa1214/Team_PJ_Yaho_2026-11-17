package com.example.yaho.constants.pay;

import feign.RequestInterceptor;
import org.springframework.context.annotation.Bean;

public class PayPayFeignConfig {

    @Bean
    public RequestInterceptor payPayFeignInterceptor(
            PayPayAuth payPayAuth,
            PayPayProperties properties
    ) {
        return new PayPayFeignInterceptor(payPayAuth, properties);
    }
}
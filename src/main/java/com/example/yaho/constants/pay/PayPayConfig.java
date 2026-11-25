package com.example.yaho.constants.pay;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class PayPayConfig {

    @Bean
    public PayPayAuth payPayAuth(PayPayProperties properties) {
        return new PayPayAuth(properties);
    }
}
package com.example.yaho.configuration.constants;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "constants.pay.paypay")
@RequiredArgsConstructor
public class ConstPayPay {
    public final String baseUrl;
    public final String apiKey;
    public final String apiSecret;
    public final String merchantId;
    public final String clientId;
    public final boolean sandbox;
    public final String redirectUrl; // 결제 후 돌아올 프론트 화면 주소

}

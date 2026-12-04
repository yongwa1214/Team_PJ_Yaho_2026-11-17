package com.example.yaho.configuration.constants;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "constants.paypay")
@RequiredArgsConstructor
public class ConstPayPay {
    public final String baseUrl;
    public final String apiKey;
    public final String apiSecret;
    public final String merchantId;
    public final String clientId;
    public final boolean sandbox;

}

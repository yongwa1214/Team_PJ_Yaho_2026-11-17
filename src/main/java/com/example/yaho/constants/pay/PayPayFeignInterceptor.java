package com.example.yaho.constants.pay;

import feign.RequestInterceptor;
import feign.RequestTemplate;

import java.nio.charset.StandardCharsets;
import java.util.Collections;

public class PayPayFeignInterceptor implements RequestInterceptor {

    private final PayPayAuth payPayAuth;
    private final PayPayProperties properties;

    public PayPayFeignInterceptor(
            PayPayAuth payPayAuth,
            PayPayProperties properties
    ) {
        this.payPayAuth = payPayAuth;
        this.properties = properties;
    }

    @Override
    public void apply(RequestTemplate template) {

        String requestUrl = template.url();
        String httpMethod = template.method();

        byte[] bodyBytes = template.body();

        String requestBody = bodyBytes == null
                ? null
                : new String(bodyBytes, StandardCharsets.UTF_8);

        String contentType = template.headers()
                .getOrDefault("Content-Type", Collections.emptyList())
                .stream()
                .findFirst()
                .orElse("application/json");

        boolean hasBody = requestBody != null && !requestBody.isEmpty();

        if (!hasBody) {
            contentType = "empty";
        }

        String authorization = payPayAuth.createAuthorizationHeader(
                requestUrl,
                httpMethod,
                requestBody,
                contentType
        );

        template.header("Authorization", authorization);
        template.header("X-ASSUME-MERCHANT", properties.getMerchantId());
        template.header("Accept", "application/json");

        if (hasBody) {
            template.header("Content-Type", contentType);
        }
    }
}
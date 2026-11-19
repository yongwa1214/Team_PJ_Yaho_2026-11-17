package com.example.yaho.configuration.constants;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@ConfigurationProperties(prefix = "constants.jwt")
@RequiredArgsConstructor
public class ConstJwt {
    private final String secretKey;
    private final String headerName;
    private final String tokenPrefix;
    private final Long accessTokenValidityMs;
    private final Long refreshTokenValidityMs;
}
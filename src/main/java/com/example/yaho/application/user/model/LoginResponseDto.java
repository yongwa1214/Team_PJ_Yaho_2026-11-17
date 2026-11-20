package com.example.yaho.application.user.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class LoginResponseDto {
    private Long userId;
    private String accessToken;
    private String refreshToken;
}

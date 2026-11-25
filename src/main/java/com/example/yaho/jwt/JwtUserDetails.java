package com.example.yaho.jwt;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@AllArgsConstructor
public class JwtUserDetails {

    private final Long userId;
    private final String role;
}
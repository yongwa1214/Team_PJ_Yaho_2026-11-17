package com.example.yaho.configuration.jwt;

import com.example.yaho.configuration.enumCode.model.user.EnumUserRole;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@AllArgsConstructor

public class JwtUserDetails {

    private final Long userId;
    private final EnumUserRole role;
}
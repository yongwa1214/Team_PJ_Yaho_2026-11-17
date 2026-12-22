package com.example.yaho.configuration.enumCode.model.user;

import com.example.yaho.configuration.enumCode.EnumMapperType;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum EnumUserMessage implements EnumMapperType {
    PHONE_ALREADY_IN_USE("USER_001", "이미 사용 중인 전화번호입니다.");

    private final String code;
    private final String value;
}

package com.example.yaho.configuration.enumCode.model.user;

import com.example.yaho.configuration.enumCode.AbstractEnumCodeConverter;
import com.example.yaho.configuration.enumCode.EnumMapperType;
import jakarta.persistence.Converter;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

// 로그인 방식. code는 DB에 저장되는 소문자 값이며, 소셜 로그인은 OAuth2 registrationId와 같다.
@Getter
@RequiredArgsConstructor
public enum EnumLoginType implements EnumMapperType {
    LOCAL("local", "일반")
    , GOOGLE("google", "구글")
    , LINE("line", "LINE")
    ;

    private final String code;
    private final String value;

    @Converter(autoApply = true)
    public static class CodeConverter extends AbstractEnumCodeConverter<EnumLoginType> {
        public CodeConverter() { super(EnumLoginType.class, false); }
    }
}

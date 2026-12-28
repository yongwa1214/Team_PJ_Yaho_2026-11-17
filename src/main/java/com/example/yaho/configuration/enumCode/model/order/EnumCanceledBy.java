package com.example.yaho.configuration.enumCode.model.order;

import com.example.yaho.configuration.enumCode.AbstractEnumCodeConverter;
import com.example.yaho.configuration.enumCode.EnumMapperType;
import jakarta.persistence.Converter;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum EnumCanceledBy implements EnumMapperType {
    USER("USER", "회원")
    , OWNER("OWNER", "사장")
    ;

    private final String code;
    private final String value;

    @Converter(autoApply = true)
    public static class CodeConverter extends AbstractEnumCodeConverter<EnumCanceledBy> {
        public CodeConverter() { super(EnumCanceledBy.class, true); }
    }
}

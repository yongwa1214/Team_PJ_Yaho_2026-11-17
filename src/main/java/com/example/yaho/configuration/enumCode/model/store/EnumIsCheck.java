package com.example.yaho.configuration.enumCode.model.store;

import com.example.yaho.configuration.enumCode.AbstractEnumCodeConverter;
import com.example.yaho.configuration.enumCode.EnumMapperType;
import jakarta.persistence.Converter;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Arrays;

@Getter
@RequiredArgsConstructor
public enum EnumIsCheck implements EnumMapperType {
    PENDDING("01","대기"),
    APPROVED("02","승인"),
    REJECTED("03","거부");

    private final String code;
    private final String value;

    @Converter(autoApply = true)
    public static class CodeConverter extends AbstractEnumCodeConverter<EnumIsCheck> {
        public CodeConverter() {
            super(EnumIsCheck.class, false);
        }
    }

    public static EnumIsCheck valueOfCode(String code) {
        return Arrays.stream(values())
                .filter(e -> e.getCode().equals(code))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown EnumIsCheck code: " + code));
    }

}

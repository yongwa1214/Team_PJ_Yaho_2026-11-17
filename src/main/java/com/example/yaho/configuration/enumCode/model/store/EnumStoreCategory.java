package com.example.yaho.configuration.enumCode.model.store;


import com.example.yaho.configuration.enumCode.AbstractEnumCodeConverter;
import com.example.yaho.configuration.enumCode.EnumMapperType;
import jakarta.persistence.Converter;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Arrays;

@Getter
@RequiredArgsConstructor
public enum EnumStoreCategory implements EnumMapperType {

    SUSHI("01","스시");


    private final String code;
    private final String value;

    @Converter(autoApply = true)
    public static class CodeConverter extends AbstractEnumCodeConverter<EnumStoreCategory> {
        public CodeConverter() {
            super(EnumStoreCategory.class, false);
        }
    }

    public static EnumStoreCategory valueOfCode(String code) {
        return Arrays.stream(values())
                .filter(e -> e.getCode().equals(code))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown EnumStoreCategory code: " + code));
    }
}

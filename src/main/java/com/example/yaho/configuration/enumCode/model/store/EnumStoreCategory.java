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

    JAPAN_FOOD("01","일식")
    ,KOREA_FOOD("02","한식")
    ,CHINA_FOOD("03","중식")
    ,INDIA_FOOD("04","인도식")
    ,MEXICO_FOOD("05","멕시코식")
    ,ITALY_FOOD("06","이탈리아식")
    ,TAIWAN_FOOD("07","대만식")
    ,DESERT("08","디저트")
    ,COFFEE("09","커피")
    ,FAST_FOOD("10","패스트푸드");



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

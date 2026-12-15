package com.example.yaho.configuration.enumCode.model.order;

import com.example.yaho.configuration.enumCode.AbstractEnumCodeConverter;
import com.example.yaho.configuration.enumCode.EnumMapperType;
import jakarta.persistence.Converter;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum EnumFulfillmentType implements EnumMapperType {
    PICKUP("01", "직접수령")
    , DELIVERY("02", "배달")
    ;

    private final String code;
    private final String value;

    @Converter(autoApply = true)
    public static class CodeConverter extends AbstractEnumCodeConverter<EnumFulfillmentType> {
        public CodeConverter() { super(EnumFulfillmentType.class, false); }
    }
}

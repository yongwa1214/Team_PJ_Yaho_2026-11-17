package com.example.yaho.configuration.enumCode.model.menu;

import com.example.yaho.configuration.enumCode.AbstractEnumCodeConverter;
import com.example.yaho.configuration.enumCode.EnumMapperType;
import jakarta.persistence.Converter;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum EnumMenuCategoryTag implements EnumMapperType {
    MAIN("MAIN", "메인")
    , SIDE("SIDE", "사이드")
    , DRINK("DRINK", "음료")
    ;

    private final String code;
    private final String value;

    @Converter(autoApply = true)
    public static class CodeConverter extends AbstractEnumCodeConverter<EnumMenuCategoryTag> {
        public CodeConverter() { super(EnumMenuCategoryTag.class, true); }
    }
}

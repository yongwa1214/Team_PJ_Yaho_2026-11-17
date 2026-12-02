package com.example.yaho.configuration.enumCode.model.menu;

import com.example.yaho.configuration.enumCode.AbstractEnumCodeConverter;
import com.example.yaho.configuration.enumCode.EnumMapperType;
import jakarta.persistence.Converter;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum EnumMenuStatus implements EnumMapperType {
    ON_SALE("on_sale", "판매중")
    , SOLD_OUT("sold_out", "품절")
    , HIDDEN("hidden", "숨김")
    , DELETED("deleted", "삭제")
    ;

    private final String code;
    private final String value;

    @Converter(autoApply = true)
    public static class CodeConverter extends AbstractEnumCodeConverter<EnumMenuStatus> {
        public CodeConverter() { super(EnumMenuStatus.class, false); }
    }
}

package com.example.yaho.configuration.enumCode.model.order;

import com.example.yaho.configuration.enumCode.AbstractEnumCodeConverter;
import com.example.yaho.configuration.enumCode.EnumMapperType;
import jakarta.persistence.Converter;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum EnumOrderStatus implements EnumMapperType {
    PENDING("01", "주문접수")
    , PREPARING("02", "조리중")
    , DELIVERING("03", "배달중")
    , COMPLETED("04", "완료")
    , CANCELED("05", "취소")

    ;

    private final String code;
    private final String value;

    @Converter(autoApply = true)
    public static class CodeConverter extends AbstractEnumCodeConverter<EnumOrderStatus> {
        public CodeConverter() { super(EnumOrderStatus.class, false); }
    }
}

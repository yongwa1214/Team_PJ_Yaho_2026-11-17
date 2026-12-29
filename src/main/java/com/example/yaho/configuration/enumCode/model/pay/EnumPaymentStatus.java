package com.example.yaho.configuration.enumCode.model.pay;

import com.example.yaho.configuration.enumCode.AbstractEnumCodeConverter;
import com.example.yaho.configuration.enumCode.EnumMapperType;
import jakarta.persistence.Converter;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum EnumPaymentStatus implements EnumMapperType {
    READY("01", "결제대기")
    , COMPLETED("02", "결제완료")
    , CANCELED("03", "결제취소")
    , FAILED("04", "결제실패")
    , REFUNDED("05", "환불완료")
    ;

    private final String code;
    private final String value;

    @Converter(autoApply = true)
    public static class CodeConverter extends AbstractEnumCodeConverter<EnumPaymentStatus> {
        public CodeConverter() { super(EnumPaymentStatus.class, false); }
    }
}

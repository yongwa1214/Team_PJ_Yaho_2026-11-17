package com.example.yaho.swagger.annotation;

import com.example.yaho.swagger.customizer.ApiErrorsCustomizer;

import com.example.yaho.configuration.exception.ErrorCode;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

// API가 돌려줄 수 있는 에러를 적는다. ApiErrorsCustomizer가 상태 코드별 응답 예시로 바꿔준다.
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface ApiErrors {

    // BusinessException으로 나가는 에러. 상태 코드와 메시지는 ErrorCode의 값을 그대로 쓴다.
    ErrorCode[] value() default {};

    // IllegalArgumentException이나 입력값 검증 실패로 나가는 400 에러의 메시지
    String[] badRequest() default {};

    // 본문 없이 상태 코드만 나가는 에러
    int[] emptyBody() default {};
}

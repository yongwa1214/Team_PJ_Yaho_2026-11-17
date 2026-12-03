package com.example.yaho.configuration.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public enum ErrorCode {
    INVALID_MENU_UPDATE(HttpStatus.BAD_REQUEST, "메뉴 수정 정보가 올바르지 않습니다."),
    INVALID_MENU_CATEGORY(HttpStatus.BAD_REQUEST, "카테고리 수정 정보가 올바르지 않습니다."),
    MENU_NOT_FOUND(HttpStatus.NOT_FOUND, "메뉴를 찾을 수 없습니다."),
    MENU_CATEGORY_NOT_FOUND(HttpStatus.NOT_FOUND, "카테고리를 찾을 수 없습니다."),
    STORE_NOT_FOUND(HttpStatus.NOT_FOUND, "매장을 찾을 수 없습니다."),
    STORE_ALREADY_EXISTS(HttpStatus.CONFLICT, "이미 등록된 가게가 있어 중복 등록할 수 없습니다."),
    USER_NOT_FOUND(HttpStatus.NOT_FOUND, "사용자를 찾을 수 없습니다."),
    CART_ITEM_NOT_FOUND(HttpStatus.NOT_FOUND, "장바구니 항목을 찾을 수 없습니다."),
    ACCESS_DENIED(HttpStatus.FORBIDDEN, "권한이 없습니다."),
    MENU_STORE_MISMATCH(HttpStatus.BAD_REQUEST, "메뉴와 매장 정보가 일치하지 않습니다."),
    INVALID_MENU_OPTION(HttpStatus.BAD_REQUEST, "존재하지 않는 옵션이 포함되어 있습니다."),
    INTERNAL_SERVER_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "서버 내부 오류가 발생했습니다.");

    private final HttpStatus status;
    private final String message;

    ErrorCode(HttpStatus status, String message) {
        this.status = status;
        this.message = message;
    }
}

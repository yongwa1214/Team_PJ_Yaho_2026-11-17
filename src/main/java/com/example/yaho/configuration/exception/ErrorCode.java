package com.example.yaho.configuration.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public enum ErrorCode {
    INVALID_MENU_UPDATE(HttpStatus.BAD_REQUEST, "메뉴 수정 정보가 올바르지 않습니다."),
    INVALID_MENU_CATEGORY(HttpStatus.BAD_REQUEST, "카테고리 수정 정보가 올바르지 않습니다."),
    MENU_NOT_FOUND(HttpStatus.NOT_FOUND, "메뉴를 찾을 수 없습니다."),
    MENU_CATEGORY_NOT_FOUND(HttpStatus.NOT_FOUND, "카테고리를 찾을 수 없습니다."),
    MENU_CATEGORY_NOT_EMPTY(HttpStatus.CONFLICT, "메뉴가 있는 카테고리는 삭제할 수 없습니다."),
    STORE_NOT_FOUND(HttpStatus.NOT_FOUND, "매장을 찾을 수 없습니다."),
    STORE_ALREADY_EXISTS(HttpStatus.CONFLICT, "이미 등록된 가게가 있어 중복 등록할 수 없습니다."),
    USER_NOT_FOUND(HttpStatus.NOT_FOUND, "사용자를 찾을 수 없습니다."),
    CART_ITEM_NOT_FOUND(HttpStatus.NOT_FOUND, "장바구니 항목을 찾을 수 없습니다."),
    ACCESS_DENIED(HttpStatus.FORBIDDEN, "권한이 없습니다."),
    INVALID_MENU_OPTION(HttpStatus.BAD_REQUEST, "존재하지 않는 옵션이 포함되어 있습니다."),
    ORDER_NOT_FOUND(HttpStatus.NOT_FOUND, "주문을 찾을 수 없습니다."),
    LOGIN_REQUIRED(HttpStatus.UNAUTHORIZED, "로그인이 필요합니다."),
    CART_EMPTY(HttpStatus.BAD_REQUEST, "장바구니가 비어 있습니다."),
    ORDER_MENU_UNAVAILABLE(HttpStatus.BAD_REQUEST, "판매중이 아닌 메뉴 또는 옵션이 포함되어 있습니다."),
    INVALID_ORDER_REQUEST(HttpStatus.BAD_REQUEST, "주문 정보가 올바르지 않습니다."),
    STORE_CLOSED(HttpStatus.BAD_REQUEST, "영업중인 가게가 아닙니다."),
    MIN_ORDER_PRICE_NOT_MET(HttpStatus.BAD_REQUEST, "최소 주문 금액을 충족하지 않습니다."),
    POINT_NOT_ENOUGH(HttpStatus.BAD_REQUEST, "보유 포인트가 부족합니다."),
    POINT_EXCEEDS_MENU_PRICE(HttpStatus.BAD_REQUEST, "포인트는 메뉴 금액까지만 사용할 수 있습니다."),
    POINT_INVALID_UNIT(HttpStatus.BAD_REQUEST, "포인트는 100P 단위로 사용할 수 있습니다."),
    PICKUP_NOT_AVAILABLE(HttpStatus.BAD_REQUEST, "방문 수령을 할 수 없는 가게입니다."),
    PAYPAY_REFUND_FAILED(HttpStatus.BAD_GATEWAY, "결제 환불에 실패했습니다. 잠시 후 다시 시도해 주세요."),
    INVALID_ORDER_STATUS_CHANGE(HttpStatus.CONFLICT, "변경할 수 없는 주문 상태입니다."),
    PAYMENT_NOT_AVAILABLE(HttpStatus.CONFLICT, "결제할 수 없는 주문입니다."),
    PAYMENT_ALREADY_COMPLETED(HttpStatus.CONFLICT, "이미 결제가 완료된 주문입니다."),
    PAYMENT_NOT_FOUND(HttpStatus.NOT_FOUND, "결제 내역을 찾을 수 없습니다."),
    PAYPAY_REQUEST_FAILED(HttpStatus.BAD_GATEWAY, "PayPay 결제 요청에 실패했습니다."),
    ADDRESS_NAME_DUPLICATED(HttpStatus.CONFLICT, "이미 사용 중인 주소 별칭입니다."),
    INTERNAL_SERVER_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "서버 내부 오류가 발생했습니다.");

    private final HttpStatus status;
    private final String message;

    ErrorCode(HttpStatus status, String message) {
        this.status = status;
        this.message = message;
    }
}

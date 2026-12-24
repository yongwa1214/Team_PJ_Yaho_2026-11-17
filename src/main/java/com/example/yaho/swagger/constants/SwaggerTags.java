package com.example.yaho.swagger.constants;

// Swagger 태그 이름. "도메인 - 대상" 형식이며, 대상(유저/사장/공통)으로 화면 그룹을 나눈다.
public final class SwaggerTags {

    public static final String USER_SUFFIX = " - 유저";
    public static final String OWNER_SUFFIX = " - 사장";
    public static final String COMMON_SUFFIX = " - 공통";

    public static final String MENU_USER = "메뉴" + USER_SUFFIX;
    public static final String MENU_OWNER = "메뉴" + OWNER_SUFFIX;

    public static final String STORE_USER = "가게" + USER_SUFFIX;
    public static final String STORE_OWNER = "가게" + OWNER_SUFFIX;

    public static final String ORDER_USER = "주문" + USER_SUFFIX;
    public static final String ORDER_OWNER = "주문" + OWNER_SUFFIX;

    public static final String REVIEW_USER = "리뷰" + USER_SUFFIX;
    public static final String REVIEW_OWNER = "리뷰" + OWNER_SUFFIX;

    public static final String SSE_USER = "알림(SSE)" + USER_SUFFIX;
    public static final String SSE_OWNER = "알림(SSE)" + OWNER_SUFFIX;

    public static final String CART_USER = "장바구니" + USER_SUFFIX;
    public static final String FAVORITE_USER = "즐겨찾기" + USER_SUFFIX;
    public static final String PAYPAY_USER = "결제(PayPay)" + USER_SUFFIX;

    public static final String ACCOUNT_COMMON = "회원" + COMMON_SUFFIX;
    public static final String MEMBER_COMMON = "마이페이지" + COMMON_SUFFIX;
    public static final String MAP_COMMON = "지도" + COMMON_SUFFIX;

    private SwaggerTags() {
    }
}

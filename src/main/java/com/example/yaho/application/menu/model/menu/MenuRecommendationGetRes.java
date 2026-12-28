package com.example.yaho.application.menu.model.menu;

import java.util.List;

// 장바구니 추천용: 가게의 사이드, 음료 메뉴
public record MenuRecommendationGetRes(
        Long storeId,
        List<MenuItemGetRes> sides,
        List<MenuItemGetRes> drinks
) {
}


package com.example.yaho.application.menu.model.menu;

import com.example.yaho.application.menu.model.category.MenuCategoryWithMenusGetRes;

import java.util.List;

// uncategorizedMenus: 카테고리가 삭제되어 연결이 끊어진 메뉴
public record MenuGetRes(
        Long storeId,
        List<MenuCategoryWithMenusGetRes> categories,
        List<MenuItemGetRes> uncategorizedMenus
) {
}

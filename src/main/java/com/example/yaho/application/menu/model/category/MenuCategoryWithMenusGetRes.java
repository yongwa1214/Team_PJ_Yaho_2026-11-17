package com.example.yaho.application.menu.model.category;

import com.example.yaho.application.menu.model.menu.MenuItemGetRes;

import java.util.List;
// 조회, 응답용
public record MenuCategoryWithMenusGetRes(
        Long mcId,
        String categoryName,
        Integer sortOrder,
        List<MenuItemGetRes> menus
) {
}

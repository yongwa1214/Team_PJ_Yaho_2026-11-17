package com.example.yaho.application.menu.model.category;

import com.example.yaho.application.menu.model.menu.MenuGetRes;

import java.util.List;
// 조회, 응답용
public record CategoryGetRes(
        Long mcId,
        String categoryName,
        Integer sortOrder,
        List<MenuGetRes> menus
) {
}

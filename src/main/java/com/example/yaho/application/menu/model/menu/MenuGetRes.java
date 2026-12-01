package com.example.yaho.application.menu.model.menu;

import com.example.yaho.application.menu.model.category.MenuCategoryWithMenusGetRes;

import java.util.List;

public record MenuGetRes(Long storeId, List<MenuCategoryWithMenusGetRes> categories) {
}

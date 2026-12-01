package com.example.yaho.application.menu.model.menu;

import com.example.yaho.application.menu.model.category.CategoryGetRes;

import java.util.List;

public record StoreMenusResponse(Long storeId, List<CategoryGetRes> categories) {
}

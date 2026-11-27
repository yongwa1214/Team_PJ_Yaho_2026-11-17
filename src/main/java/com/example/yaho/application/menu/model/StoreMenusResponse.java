package com.example.yaho.application.menu.model;

import java.util.List;

public record StoreMenusResponse(Long storeId, List<MenuSummary> menus) {
    public record MenuSummary(
            Long menuId,
            String menuName,
            String menuDescription,
            Integer price,
            Integer taxPrice,
            String menuImage
    ) {
    }
}

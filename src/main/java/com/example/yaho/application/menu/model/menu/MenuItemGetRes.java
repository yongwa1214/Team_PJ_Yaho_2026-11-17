package com.example.yaho.application.menu.model.menu;

import com.example.yaho.configuration.enumCode.model.menu.EnumMenuStatus;

public record MenuItemGetRes(
        Long menuId,
        String menuName,
        String menuDescription,
        Integer price,
        Integer taxPrice,
        String menuImage,
        EnumMenuStatus status,
        boolean hotMenu
) {
}

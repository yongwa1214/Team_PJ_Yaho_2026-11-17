package com.example.yaho.application.menu.model.option;

import com.example.yaho.configuration.enumCode.model.menu.EnumMenuStatus;

import java.util.List;

public record MenuOptionGetRes(
        Long menuId,
        String menuName,
        String menuDescription,
        Integer price,
        Integer taxPrice,
        String menuImage,
        EnumMenuStatus status,
        boolean hotMenu,
        List<MenuOptionGetParentsRes> options
) {
}

package com.example.yaho.application.menu.model.menu;

import com.fasterxml.jackson.annotation.JsonInclude;

public record MenuItemGetRes(
        Long menuId,
        String menuName,
        String menuDescription,
        Integer price,
        Integer taxPrice,
        String menuImage,
        @JsonInclude(JsonInclude.Include.NON_NULL) Boolean soldOut,
        @JsonInclude(JsonInclude.Include.NON_NULL) Boolean isHide
) {
}

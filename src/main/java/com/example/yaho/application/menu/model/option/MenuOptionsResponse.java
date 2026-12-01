package com.example.yaho.application.menu.model.option;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;

public record MenuOptionsResponse(
        Long menuId,
        String menuName,
        String menuDescription,
        Integer price,
        Integer taxPrice,
        String menuImage,
        boolean soldOut,
        @JsonInclude(JsonInclude.Include.NON_NULL) Boolean isHide,
        List<MenuOptionGetParentsRes> options
) {
}

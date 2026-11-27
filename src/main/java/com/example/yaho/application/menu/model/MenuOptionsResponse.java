package com.example.yaho.application.menu.model;

import java.util.List;

public record MenuOptionsResponse(
        Long menuId,
        String menuName,
        String menuDescription,
        Integer price,
        Integer taxPrice,
        String menuImage,
        boolean soldOut,
        List<MenuOptionItem> options
) {
    public record MenuOptionItem(
            Long moId,
            String optionName,
            Integer optionPrice,
            Integer taxPrice,
            Boolean isRequired,
            List<MenuOptionChild> children
    ) {
    }

    public record MenuOptionChild(
            Long moId,
            String optionName,
            Integer optionPrice,
            Integer taxPrice,
            Boolean isRequired
    ) {
    }
}

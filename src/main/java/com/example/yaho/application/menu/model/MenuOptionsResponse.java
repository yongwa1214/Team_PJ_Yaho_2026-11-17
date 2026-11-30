package com.example.yaho.application.menu.model;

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

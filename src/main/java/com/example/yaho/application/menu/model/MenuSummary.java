package com.example.yaho.application.menu.model;

import com.fasterxml.jackson.annotation.JsonInclude;

public record MenuSummary(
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

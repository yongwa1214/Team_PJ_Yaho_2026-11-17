package com.example.yaho.application.menu.model;

import java.util.List;

public record MenuOptionItem(
        Long moId,
        String optionName,
        Integer optionPrice,
        Integer taxPrice,
        Boolean isRequired,
        List<MenuOptionChild> children
) {
}

package com.example.yaho.application.menu.model.option;

import java.util.List;

public record MenuOptionGetParentsRes(
        Long moId,
        String optionName,
        Integer optionPrice,
        Integer taxPrice,
        Boolean isRequired,
        List<MenuOptionChildGetRes> children
) {
}

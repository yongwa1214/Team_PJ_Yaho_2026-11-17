package com.example.yaho.application.menu.model.option;

public record MenuOptionChildGetRes(
        Long moId,
        String optionName,
        Integer optionPrice,
        Boolean isRequired
) {
}

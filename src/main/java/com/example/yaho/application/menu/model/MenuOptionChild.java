package com.example.yaho.application.menu.model;

public record MenuOptionChild(
        Long moId,
        String optionName,
        Integer optionPrice,
        Integer taxPrice,
        Boolean isRequired
) {
}

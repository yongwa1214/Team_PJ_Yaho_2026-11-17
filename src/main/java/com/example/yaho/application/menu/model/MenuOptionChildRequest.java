package com.example.yaho.application.menu.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record MenuOptionChildRequest(
        @NotBlank String optionName,
        @NotNull @PositiveOrZero Integer optionPrice,
        boolean isRequired
) {
}

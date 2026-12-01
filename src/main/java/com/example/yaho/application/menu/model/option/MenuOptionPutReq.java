package com.example.yaho.application.menu.model.option;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record MenuOptionPutReq(
        @NotBlank String optionName,
        @NotNull @PositiveOrZero Integer optionPrice,
        Boolean isRequired
) {
}

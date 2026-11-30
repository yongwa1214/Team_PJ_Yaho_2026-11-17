package com.example.yaho.application.menu.model;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.util.List;

public record MenuOptionsCreateRequest(
        @NotBlank String optionName,
        @NotNull @PositiveOrZero Integer optionPrice,
        boolean isRequired,
        List<@Valid MenuOptionChildRequest> children
) {
}

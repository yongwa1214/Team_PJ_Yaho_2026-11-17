package com.example.yaho.application.menu.model.option;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.util.List;

public record MenuOptionsCreateRequest(
        Long parentId,
        @NotBlank String optionName,
        @NotNull @PositiveOrZero Integer optionPrice,
        boolean isRequired,
        List<@Valid MenuOptionChildRequest> children
) {
}

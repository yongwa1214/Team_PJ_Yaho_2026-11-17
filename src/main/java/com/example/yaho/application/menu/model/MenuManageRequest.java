package com.example.yaho.application.menu.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.Valid;

import java.util.List;

public record MenuManageRequest(
        Long menuId,

        @NotNull
        Long mcId,

        @NotBlank
        String menuName,

        @NotBlank
        String menuDescription,

        @NotNull @PositiveOrZero
        Integer price,

        List<@Valid MenuOptionsCreateRequest> options,

        boolean soldOut,
        boolean isHide
) {
}

package com.example.yaho.application.menu.model.menu;

import com.example.yaho.configuration.enumCode.model.menu.EnumMenuStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record MenuPutReq(
        @NotNull Long menuId,
        @NotNull Long mcId,
        @NotBlank String menuName,
        @NotBlank String menuDescription,
        @NotNull @PositiveOrZero Integer price,
        EnumMenuStatus status,
        Boolean hotMenu
) {
}

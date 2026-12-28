package com.example.yaho.application.menu.model.menu;

import com.example.yaho.application.menu.model.option.MenuOptionPostReq;
import com.example.yaho.configuration.enumCode.model.menu.EnumMenuStatus;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.util.List;

public record MenuPostReq(
        @NotNull Long mcId,
        @NotBlank String menuName,
        @NotBlank String menuDescription,
        @NotNull @PositiveOrZero Integer price,
        List<@Valid MenuOptionPostReq> options,
        EnumMenuStatus status,
        Boolean hotMenu
) {
}

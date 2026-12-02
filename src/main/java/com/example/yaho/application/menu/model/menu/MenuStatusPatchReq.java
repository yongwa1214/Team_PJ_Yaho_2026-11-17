package com.example.yaho.application.menu.model.menu;

import com.example.yaho.configuration.enumCode.model.menu.EnumMenuStatus;
import jakarta.validation.constraints.NotNull;

public record MenuStatusPatchReq(
        @NotNull Long menuId,
        @NotNull EnumMenuStatus status
) {
}

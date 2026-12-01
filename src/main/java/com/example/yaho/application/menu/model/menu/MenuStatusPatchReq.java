package com.example.yaho.application.menu.model.menu;

import jakarta.validation.constraints.NotNull;

public record MenuStatusPatchReq(
        @NotNull Long menuId,
        Boolean soldOut,
        Boolean isHide
) {
}

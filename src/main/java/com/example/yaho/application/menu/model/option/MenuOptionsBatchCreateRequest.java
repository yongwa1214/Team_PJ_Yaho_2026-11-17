package com.example.yaho.application.menu.model.option;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record MenuOptionsBatchCreateRequest(
        @NotNull Long menuId,
        @NotEmpty List<@Valid MenuOptionsCreateRequest> options
) {
}

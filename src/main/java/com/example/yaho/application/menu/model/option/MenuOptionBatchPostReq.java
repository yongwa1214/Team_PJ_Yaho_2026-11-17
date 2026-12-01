package com.example.yaho.application.menu.model.option;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record MenuOptionBatchPostReq(
        @NotNull Long menuId,
        @NotEmpty List<@Valid MenuOptionDto> options
) {
}

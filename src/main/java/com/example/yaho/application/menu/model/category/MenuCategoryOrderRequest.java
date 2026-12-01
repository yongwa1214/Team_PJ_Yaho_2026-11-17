package com.example.yaho.application.menu.model.category;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record MenuCategoryOrderRequest(
        @NotNull Long mcId,
        @NotNull @PositiveOrZero Integer sortOrder
) {
}

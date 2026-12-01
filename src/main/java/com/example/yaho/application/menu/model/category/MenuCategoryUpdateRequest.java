package com.example.yaho.application.menu.model.category;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record MenuCategoryUpdateRequest(
        @NotNull Long mcId,
        @NotBlank String categoryName
) {
}

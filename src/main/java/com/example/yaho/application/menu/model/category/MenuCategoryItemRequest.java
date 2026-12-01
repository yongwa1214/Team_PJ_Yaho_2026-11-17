package com.example.yaho.application.menu.model.category;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;

public record MenuCategoryItemRequest(
        @NotBlank String categoryName,
        @PositiveOrZero Integer sortOrder
) {
}

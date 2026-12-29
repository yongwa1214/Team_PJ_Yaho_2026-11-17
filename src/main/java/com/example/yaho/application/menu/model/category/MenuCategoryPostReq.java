package com.example.yaho.application.menu.model.category;

import com.example.yaho.configuration.enumCode.model.menu.EnumMenuCategoryTag;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;

public record MenuCategoryPostReq(
        @NotBlank String categoryName,
        @PositiveOrZero Integer sortOrder,
        // 메인, 사이드, 음료. 생략하면 분류 없음
        EnumMenuCategoryTag mcTag
) {
}

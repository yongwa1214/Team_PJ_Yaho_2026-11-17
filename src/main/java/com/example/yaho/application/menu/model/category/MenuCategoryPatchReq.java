package com.example.yaho.application.menu.model.category;

import com.example.yaho.configuration.enumCode.model.menu.EnumMenuCategoryTag;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record MenuCategoryPatchReq(
        @NotNull Long mcId,
        @NotBlank String categoryName,
        // 메인, 사이드, 음료. 생략하면 기존 값을 유지
        EnumMenuCategoryTag mcTag
) {
}

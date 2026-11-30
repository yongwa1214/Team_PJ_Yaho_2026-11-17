package com.example.yaho.application.menu.model;

import java.util.List;

public record CategorySummary(
        Long mcId,
        String categoryName,
        Integer sortOrder,
        List<MenuSummary> menus
) {
}

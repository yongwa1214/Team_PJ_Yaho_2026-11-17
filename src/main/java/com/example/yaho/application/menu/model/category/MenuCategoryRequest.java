package com.example.yaho.application.menu.model;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record MenuCategoryRequest(
        List<MenuCategoryItemRequest> categories
) {
}

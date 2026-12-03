package com.example.yaho.application.menu.model.option;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;

import java.util.List;

public record MenuOptionPostReq(
        @NotBlank String optionName,
        boolean isRequired,
        List<@Valid MenuOptionChildDto> children
) {
}

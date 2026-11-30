package com.example.yaho.application.cart.model;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

@AllArgsConstructor
@Getter
public class CartPostReq {
    @NotNull
    private Long storeId;
    @NotNull
    private Long menuId;

    @NotNull
    @Min(value = 1, message = "최소 수량은 1입니다.")
    private Integer quantity;

    private List<Long> options;
}

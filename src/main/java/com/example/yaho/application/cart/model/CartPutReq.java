package com.example.yaho.application.cart.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

@Getter
@AllArgsConstructor
public class CartPutReq {
    @NotNull
    private Long cartId;

    @NotNull
    @Min(value = 1, message = "수량은 1 이상이어야 합니다.")
    private Integer quantity;
}

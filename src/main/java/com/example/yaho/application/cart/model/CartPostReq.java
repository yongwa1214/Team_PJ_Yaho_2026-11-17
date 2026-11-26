package com.example.yaho.application.cart.model;

import jakarta.validation.constraints.Min;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

@AllArgsConstructor
@Getter
public class CartPostReq {
    private Long storeId;
    private Long menuId;

    @Min(value = 1, message = "최소 수량은 1입니다.")
    private Integer quantity;

    private List<Integer> options;
}

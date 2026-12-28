package com.example.yaho.application.cart.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.util.List;

@Getter
@AllArgsConstructor
public class CartPutReq {
    @NotNull
    private Long cartId;

    @NotNull
    @Min(value = 1, message = "수량은 1 이상이어야 합니다.")
    private Integer quantity;

    // 생략하면 기존 옵션을 유지하고, 빈 목록이면 옵션을 모두 제거한다.
    private List<Long> options;
}

package com.example.yaho.application.cart.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Builder
public class CartGetRes {
    private Long cartId;
    private Long menuId;
    private String menuName;
    private String menuImage;
    private Integer price;
    private Integer quantity;
    private List<CartOptionDto> options;
}

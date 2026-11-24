package com.example.yaho.application.cart.model;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

@AllArgsConstructor
@Getter
public class CartPostReq {
    private Long storeId;
    private Long menuId;
    private Integer quantity;
    private List<Integer> options;
}

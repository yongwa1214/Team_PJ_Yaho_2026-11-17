package com.example.yaho.application.cart.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CartOptionDto {
    private Long optionId;
    private String optionName;
    private Integer optionPrice;
}

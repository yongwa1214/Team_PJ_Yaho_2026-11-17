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
    private String optionGroupName; // 부모 옵션의 이름. 부모가 없으면 null
    private String optionName;
    private Integer optionPrice;
}

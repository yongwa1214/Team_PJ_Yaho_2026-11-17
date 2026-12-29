package com.example.yaho.application.order.model;

import lombok.Builder;
import lombok.Getter;

// 주문 상세의 옵션 하나 (주문 시점의 이름·가격)
@Getter
@Builder
public class OrderOptionDto {
    private String optionGroupName;
    private String optionName;
    private Integer optionPrice;
}

package com.example.yaho.application.order.model;

import lombok.Builder;
import lombok.Getter;

import java.util.List;

// 주문 상세의 메뉴 하나
@Getter
@Builder
public class OrderMenuDto {
    private Long menuId;
    private String menuName;
    // 현재 메뉴의 이미지. 메뉴가 삭제됐거나 이미지가 없으면 null
    private String menuImage;
    private Integer menuAmount;
    // 주문 시점의 메뉴 1개 가격 (옵션 제외)
    private Integer basePrice;
    // 옵션·수량을 반영한 합계
    private Integer lineTotalPrice;
    private List<OrderOptionDto> options;
}

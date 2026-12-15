package com.example.yaho.application.order.model;

import com.example.yaho.configuration.enumCode.model.order.EnumFulfillmentType;
import com.example.yaho.configuration.enumCode.model.order.EnumOrderStatus;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

// 주문 목록의 항목 하나
@Getter
@Builder
public class OrderListDto {
    private Long orderId;
    private Long storeId;
    private String storeName;
    // 가게 이미지. 없으면 null
    private String storeImage;
    private LocalDateTime createdAt;
    private EnumOrderStatus orderStatus;
    private EnumFulfillmentType fulfillmentType;
    // 첫 번째 메뉴명과 전체 메뉴 종류 수 (예: "치킨 외 2건"은 화면에서 조합)
    private String firstMenuName;
    private Integer menuCount;
    private Integer totalPrice;
    private Integer pointAmount;
}

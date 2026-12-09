package com.example.yaho.application.order.model;

import com.example.yaho.configuration.enumCode.model.order.EnumFulfillmentType;
import com.example.yaho.configuration.enumCode.model.order.EnumOrderStatus;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Builder
public class OrderDetailGetRes {
    private Long orderId;
    private Long storeId;
    private String storeName;
    private LocalDateTime createdAt;
    private EnumOrderStatus orderStatus;
    private EnumFulfillmentType fulfillmentType;
    private String phone;
    private String postcode;
    private String address;
    private String addressDetail;
    private String storeRequest;
    private List<OrderMenuDto> menus;
    // 메뉴 합계 (배달비 제외)
    private Integer menuTotalPrice;
    private Integer deliveryFee;
    // 메뉴 합계 + 배달비 (포인트 차감 전)
    private Integer totalPrice;
    private Integer pointAmount;
    // 실제 결제 금액 (totalPrice - pointAmount)
    private Integer paymentAmount;
}

package com.example.yaho.application.order.model;

import com.example.yaho.configuration.enumCode.model.order.EnumCanceledBy;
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
    // 가게 이미지. 없으면 null
    private String storeImage;
    private String storePhone;
    // 주문번호와 결제일시. 결제 전 주문은 null
    private String merchantPaymentId;
    private LocalDateTime paidAt;
    // 취소하지 않은 주문은 null
    private OrderRefundDto refund;
    private LocalDateTime createdAt;
    private EnumOrderStatus orderStatus;
    private EnumFulfillmentType fulfillmentType;
    private String phone;
    private String postcode;
    private String address;
    private String addressDetail;
    private String storeRequest;
    private String riderRequest;
    // null이면 바로 수령
    private LocalDateTime pickupTime;
    private LocalDateTime acceptedAt;
    private LocalDateTime estimatedAt;
    private LocalDateTime completedAt;
    private LocalDateTime canceledAt;
    private EnumCanceledBy canceledBy;
    private String cancelReason;
    private List<OrderMenuDto> menus;
    // 메뉴 합계 (추가 요금 제외)
    private Integer menuTotalPrice;
    // 배달이면 배달비, 직접수령이면 포장비
    private Integer extraFee;
    // 메뉴 합계 + 추가 요금 (포인트 차감 전)
    private Integer totalPrice;
    private Integer pointAmount;
    // 실제 결제 금액 (totalPrice - pointAmount)
    private Integer paymentAmount;
}

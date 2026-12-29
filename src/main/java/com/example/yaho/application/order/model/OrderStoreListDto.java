package com.example.yaho.application.order.model;

import com.example.yaho.configuration.enumCode.model.order.EnumCanceledBy;
import com.example.yaho.configuration.enumCode.model.order.EnumFulfillmentType;
import com.example.yaho.configuration.enumCode.model.order.EnumOrderStatus;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

// 가게 주문 목록의 항목 하나
@Getter
@Builder
public class OrderStoreListDto {
    private Long orderId;
    // 주문번호
    private String merchantPaymentId;
    // 취소하지 않은 주문은 null
    private EnumCanceledBy canceledBy;
    private String cancelReason;
    private LocalDateTime createdAt;
    private EnumOrderStatus orderStatus;
    private EnumFulfillmentType fulfillmentType;
    private String phone;
    // 배달 주소. 직접수령이면 null일 수 있다.
    private String postcode;
    private String address;
    private String addressDetail;
    // 첫 번째 메뉴명과 전체 메뉴 종류 수 (예: "치킨 외 2건"은 화면에서 조합)
    private String firstMenuName;
    private Integer menuCount;
    private Integer totalPrice;
    // 실제 결제 금액 (totalPrice - pointAmount)
    private Integer paymentAmount;
}

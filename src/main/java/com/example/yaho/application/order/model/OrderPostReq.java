package com.example.yaho.application.order.model;

import com.example.yaho.configuration.enumCode.model.order.EnumFulfillmentType;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

// 주문 생성 요청. 주문 대상 메뉴와 금액은 서버가 장바구니에서 계산하므로 받지 않는다.
@Getter
@NoArgsConstructor
public class OrderPostReq {

    // 수령 방식. JSON에는 "직접수령", "배달"로 전달한다.
    @NotNull(message = "수령 방식은 필수입니다.")
    private EnumFulfillmentType fulfillmentType;

    private String phone;
    private String postcode;
    private String address;
    private String addressDetail;
    private String storeRequest;

    // 배달 기사 요청사항. 배달 주문에만 저장한다.
    @Size(max = 255, message = "배달 요청사항은 255자까지 입력할 수 있습니다.")
    private String riderRequest;

    // 수령 희망 시각. 직접수령 주문에만 저장하며, 생략하면 바로 수령
    @Future(message = "수령 희망 시각은 현재 이후여야 합니다.")
    private LocalDateTime pickupTime;

    @Min(value = 0, message = "사용 포인트는 0 이상이어야 합니다.")
    private Integer pointAmount;
}

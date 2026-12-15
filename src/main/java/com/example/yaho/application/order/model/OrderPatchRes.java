package com.example.yaho.application.order.model;

import com.example.yaho.configuration.enumCode.model.order.EnumOrderStatus;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class OrderPatchRes {
    private Long orderId;
    private EnumOrderStatus orderStatus;
}

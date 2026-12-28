
package com.example.yaho.application.store.model;

import com.example.yaho.configuration.enumCode.model.store.EnumIsCheck;
import com.example.yaho.entity.Address;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

@Getter
@Builder
@AllArgsConstructor
public class GetStoreResOwner {

    private Long storeId;
    private String storeName;
    private String storeDescription;
    private String event;
    private String storePhone;

    private Address address;

    private LocalTime openHours;
    private LocalTime closeHours;

    private Integer minOrderPrice;
    private Integer deliveryFee;

    private String storeImage;
    private String licenseNum;

    // 추가된 매장 정보
    private String holidayNotice;
    private LocalDate openDate;

    private Integer favoritesCount;
    private BigDecimal storeScore;

    private boolean isOpen;
    private boolean isPickup;

    private EnumIsCheck isCheck;
}

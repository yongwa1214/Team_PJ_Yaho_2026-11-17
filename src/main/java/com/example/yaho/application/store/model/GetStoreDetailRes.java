
package com.example.yaho.application.store.model;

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
public class GetStoreDetailRes {

    private Long storeId;
    private String storeName;
    private String storeImage;
    private Address address;
    private String storeDescription;

    private LocalTime openHours;
    private LocalTime closeHours;

    private BigDecimal storeScore;
    private Integer minOrderPrice;
    private Integer deliveryFee;

    private Boolean isOpen;
    private Boolean isPickup;

    // 신규 추가 컬럼
    private String holidayNotice;
    private LocalDate openDate;
    private String licenseNum;
}

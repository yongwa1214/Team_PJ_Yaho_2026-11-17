
package com.example.yaho.application.store.model;

import com.example.yaho.entity.Address;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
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
}

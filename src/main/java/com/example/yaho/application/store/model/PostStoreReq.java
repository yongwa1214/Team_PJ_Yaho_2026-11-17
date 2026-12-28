
package com.example.yaho.application.store.model;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDate;

@Getter
@AllArgsConstructor
public class PostStoreReq {

    private String storeName;
    private String storeDescription;
    private String storePhone;

    private String postcode;
    private String address;
    private String addressDetail;

    private String licenseNum;

    private String holidayNotice;
    private LocalDate openDate;
}

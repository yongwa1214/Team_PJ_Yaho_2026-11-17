
package com.example.yaho.application.store.model;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class GetStoreSalesReq {

    // 조회 시작일
    private LocalDate startDate;

    // 조회 종료일
    private LocalDate endDate;

    // 조회 구분 (DAILY 또는 MONTHLY)
    private String period;
}

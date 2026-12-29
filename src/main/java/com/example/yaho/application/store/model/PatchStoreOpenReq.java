package com.example.yaho.application.store.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@AllArgsConstructor
@NoArgsConstructor
public class PatchStoreOpenReq {

    // 둘 중 하나 이상을 보낸다. 생략한 값은 유지한다.
    private Boolean isOpen;
    private Boolean isPickup;
}
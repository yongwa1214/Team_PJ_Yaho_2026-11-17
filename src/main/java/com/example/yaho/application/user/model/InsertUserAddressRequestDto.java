package com.example.yaho.application.user.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class InsertUserAddressRequestDto {
    private Long userId;
    private String postcode;
    private String address;
    private String addressDetail;
    private boolean isDefault;
    private String addressName;
}

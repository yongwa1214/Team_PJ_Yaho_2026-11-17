package com.example.yaho.application.user.model;

import jakarta.validation.constraints.NotBlank;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserAddressRequestDto {
    @NotBlank(message = "우편번호는 필수입니다.")
    private String postcode;

    @NotBlank(message = "주소는 필수입니다.")
    private String address;

    @NotBlank(message = "상세 주소는 필수입니다.")
    private String addressDetail;

    @JsonProperty("isDefault")
    private boolean isDefault;
}

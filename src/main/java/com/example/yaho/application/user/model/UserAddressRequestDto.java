package com.example.yaho.application.user.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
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

    @Size(max = 20, message = "주소 별칭은 20자 이하여야 합니다.")
    private String addressName;

    @JsonProperty("isDefault")
    private boolean isDefault;
}

package com.example.yaho.application.user.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class UpdateMyPageRequestDto {

    @NotBlank(message = "전화번호는 필수입니다.")
    @Pattern(regexp = "^[0-9]{8,}$", message = "전화번호는 하이푼 제외 8자리 이상이어야 합니다.")
    private String phone;

    @NotBlank(message = "우편번호는 필수입니다.")
    private String homePostcode;

    @NotBlank(message = "기본주소는 필수입니다.")
    private String homeAddress;

    @NotBlank(message = "상세주소는 필수 입력입니다.")
    private String homeAddressDetail;

    @NotBlank(message = "우편번호는 필수입니다.")
    private String deliveryPostcode;

    @NotBlank(message = "기본주소는 필수입니다.")
    private String deliveryAddress;

    @NotBlank(message = "상세주소는 필수 입력입니다.")
    private String deliveryAddressDetail;

}

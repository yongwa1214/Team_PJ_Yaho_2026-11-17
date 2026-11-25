package com.example.yaho.application.pay.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@AllArgsConstructor
public class PayReq {

    @NotNull
    @Positive
    private Integer amount;

    @NotBlank
    private String orderDescription;

    private String redirectUrl;


}
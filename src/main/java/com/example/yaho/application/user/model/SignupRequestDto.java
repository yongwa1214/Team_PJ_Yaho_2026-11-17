package com.example.yaho.application.user.model;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SignupRequestDto {
    private String  role,
                    name,
                    email,
                    password,
                    phone;
}

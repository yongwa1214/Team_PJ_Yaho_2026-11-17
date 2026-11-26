package com.example.yaho.application.account.model;

import com.example.yaho.configuration.enumCode.model.user.EnumUserRole;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class LoginResponseDto {
    private Long userId;
    private String name;
    private String email;
    private EnumUserRole role;
}

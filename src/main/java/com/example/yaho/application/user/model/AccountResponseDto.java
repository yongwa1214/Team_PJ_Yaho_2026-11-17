package com.example.yaho.application.user.model;

import com.example.yaho.configuration.enumCode.model.user.EnumLoginType;
import com.example.yaho.configuration.enumCode.model.user.EnumUserRole;
import com.example.yaho.entity.user.Users;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AccountResponseDto {
    private String name;
    private String email;
    private String phone;
    private Integer point;
    private EnumLoginType loginType;

    public static AccountResponseDto from(Users user){
        return AccountResponseDto.builder()
                .name(user.getName())
                .email(user.getEmail())
                .phone(user.getPhone())
                .point(user.getPoint())
                .loginType(user.getLoginType())
                .build();
    }
}

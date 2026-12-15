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
    private Long userId;
    private EnumUserRole role;
    private String name;
    private String email;
    private String phone;
    private Integer point;
    private Boolean status;
    private EnumLoginType loginType;

    public static AccountResponseDto from(Users user){
        return AccountResponseDto.builder()
                .userId(user.getUserId())
                .role(user.getRole())
                .name(user.getName())
                .email(user.getEmail())
                .phone(user.getPhone())
                .point(user.getPoint())
                .status(user.getStatus())
                .loginType(user.getLoginType())
                .build();
    }
}

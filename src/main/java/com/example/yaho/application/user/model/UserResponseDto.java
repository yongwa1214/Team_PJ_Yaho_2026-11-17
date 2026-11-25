package com.example.yaho.application.user.model;

import com.example.yaho.configuration.enumCode.model.user.EnumUserRole;
import com.example.yaho.entity.user.Users;
import lombok.*;
import org.apache.catalina.User;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserResponseDto {
    private Long userId;
    private EnumUserRole role;
    private String name;
    private String email;
    private String phone;
    private Integer point;
    private Boolean status;
    private String loginType;

    public static UserResponseDto from(Users user){
        return UserResponseDto.builder()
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

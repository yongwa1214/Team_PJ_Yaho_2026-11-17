package com.example.yaho.application.account.model;

import com.example.yaho.configuration.enumCode.model.user.EnumUserRole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SignupRequestDto {

    @NotBlank(message = "역할은 필수입니다.")
    @Pattern(
            regexp = "^(유저|사장|USER|OWNER)$",
            message = "역할은 유저 또는 사장이어야 합니다."
    )
    private EnumUserRole role;

    @NotBlank(message = "이름은 필수입니다.")
    private String  name;

    @NotBlank(message = "이메일은 필수입니다.")
    @Email(message = "이메일 형식이 올바르지 않습니다.")
    private String  email;

    @NotBlank(message = "비밀번호는 필수입니다.")
    @Pattern(
            regexp = "^(?=.*[A-Za-z])(?=.*\\d)(?=.*[@$!%*#?&^()_+=-]).{8,20}$",
            message = "비밀번호는 8~20자이며 영문, 숫자, 특수문자를 각각 1자 이상 포함해야 합니다."
    )
    private String  password;

    @NotBlank(message = "전화번호는 필수입니다.")
    @Pattern(
            regexp = "^\\d{3}-\\d{4}-\\d{4}$",
            message = "전화번호는 3자리-4자리-4자리 숫자 형식이어야 합니다."
    )
    private String  phone;
}

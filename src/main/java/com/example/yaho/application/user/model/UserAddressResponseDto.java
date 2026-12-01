package com.example.yaho.application.user.model;

import com.example.yaho.entity.user.UserAddress;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserAddressResponseDto {
    private Long addressId;
    private String postcode;
    private String address;
    private String addressDetail;
    private boolean isDefault;
    private LocalDateTime usedAt;

    public static UserAddressResponseDto from(UserAddress entity) {
        return new UserAddressResponseDto(
                entity.getAddressId(),
                entity.getAddress().getPostcode(),
                entity.getAddress().getAddress(),
                entity.getAddress().getAddressDetail(),
                entity.isDefault(),
                entity.getUsedAt()
        );
    }
}

package com.example.yaho.application.user;

import com.example.yaho.application.user.model.InsertUserAddressRequestDto;
import com.example.yaho.application.user.model.UserAddressResponseDto;
import com.example.yaho.entity.user.UserAddress;
import com.example.yaho.entity.user.Users;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;
/*
*
*
* */

@Mapper
public interface UserMapper {

    void resetDefaultAddress(@Param("userId") Long userId);

    void insertUserAddress(InsertUserAddressRequestDto requestDto);

    List<UserAddressResponseDto> findUserAddressesByUserId(@Param("userId") Long userId);

    UserAddressResponseDto findUserAddress(@Param("addressId") Long addressId, @Param("userId") Long userId);

    int updateUserAddress(@Param("addressId") Long addressId,
                          @Param("userId") Long userId,
                          @Param("postcode") String postcode,
                          @Param("address") String address,
                          @Param("addressDetail") String addressDetail,
                          @Param("isDefault") boolean isDefault);

    int deleteUserAddress(@Param("addressId") Long addressId, @Param("userId") Long userId);

    Long findMostRecentlyUsedAddressId(@Param("userId") Long userId);

    int setDefaultAddress(@Param("addressId") Long addressId, @Param("userId") Long userId);

    int existsByEmail(@Param("email") String email);

    int existsByPhoneAndUserIdNot(@Param("phone") String phone, @Param("userId") Long userId);

    Users findById(Long userId);

//    int insertUser (Users user);

    Users findByEmail(String mail);
}

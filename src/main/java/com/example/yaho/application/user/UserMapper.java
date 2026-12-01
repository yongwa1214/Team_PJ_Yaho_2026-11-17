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

    void resetDefaultAddress(Long userId);

    void insertUserAddress(InsertUserAddressRequestDto requestDto);

//  List<UserAddressResponseDto> findAddressesByUserIdOrderByDefaultAndRegistered(Long userId);

    int existsByEmail(@Param("email") String email);

    Users findById(Long userId);

//    int insertUser (Users user);

    Users findByEmail(String mail);
}

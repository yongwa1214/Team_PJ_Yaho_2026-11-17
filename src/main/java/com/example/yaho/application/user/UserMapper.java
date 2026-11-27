package com.example.yaho.application.user;

import com.example.yaho.entity.user.Users;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;


@Mapper
public interface UserMapper {

    int existsByEmail(@Param("email") String email);

    Users findById(Long userId);

    int insertUser (Users user);

    Users findByEmail(String mail);
}

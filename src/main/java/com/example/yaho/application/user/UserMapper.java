package com.example.yaho.application.user;

import com.example.yaho.entity.user.Users;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserMapper {
    Users findByEmail(String mail);
}

package com.example.yaho.application.member;

import com.example.yaho.application.member.model.MypageResponseDto;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface MemberMapper {

    MypageResponseDto findMypageByUserId(@Param("userId") Long userId);
}

package com.example.yaho.application.member;

import com.example.yaho.application.member.model.MypageResponseDto;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class MemberService {

    private final MemberMapper memberMapper;

    public MypageResponseDto getMypage(Long userId) {
        return memberMapper.findMypageByUserId(userId);
    }
}

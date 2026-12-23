package com.example.yaho.application.member;

import com.example.yaho.configuration.exception.BusinessException;
import com.example.yaho.configuration.exception.ErrorCode;
import com.example.yaho.configuration.jwt.JwtUserDetails;
import com.example.yaho.swagger.MemberDocs;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/member")
@RequiredArgsConstructor
public class MemberController implements MemberDocs {

    private final MemberService memberService;

    @GetMapping("/mypage")
    public ResponseEntity<?> getMypage(@AuthenticationPrincipal JwtUserDetails userDetails){
        if (userDetails == null) {
            throw new BusinessException(ErrorCode.LOGIN_REQUIRED);
        }
        return ResponseEntity.ok(memberService.getMypage(userDetails.getUserId()));
    }

}

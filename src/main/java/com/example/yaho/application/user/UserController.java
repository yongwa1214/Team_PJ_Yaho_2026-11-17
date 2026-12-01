package com.example.yaho.application.user;

import com.example.yaho.application.user.model.*;
import com.example.yaho.configuration.jwt.JwtProvider;
import com.example.yaho.configuration.jwt.JwtUserDetails;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final JwtProvider jwtProvider;

    // 로그아웃
    @DeleteMapping("/logout")
    public ResponseEntity<?> logout(HttpServletResponse response) {
        userService.logout(response);
        return ResponseEntity.ok().build();
    }

    // Access Token 재발급
    @PostMapping("/reissue")
    public ResponseEntity<?> reissue(
            HttpServletRequest request,
            HttpServletResponse response
    ) {
        userService.reissue(request, response);
        return ResponseEntity.ok().build();
    }

    // 이메일 중복 확인
    @PostMapping("/email-duplication")
    public ResponseEntity<?> checkEmailDuplication(
            @RequestBody EmailDuplicationRequestDto requestDto
    ) {
        String status = userService.checkEmailDuplication(requestDto.getEmail());

        EmailDuplicationResponseDto responseDto =
                new EmailDuplicationResponseDto(status);

        return ResponseEntity.ok(responseDto);
    }

    // 로그인 상세
    @PostMapping("/login-detail")
    public ResponseEntity<AccountResponseDto> loginDetail(
            @RequestBody LoginRequestDto requestDto,
            HttpServletResponse response
    ) {
        AccountResponseDto responseDto =
                userService.loginDetail(requestDto, response);

        return ResponseEntity.ok(responseDto);
    }

    // 내 정보 상세 조회
    @GetMapping("/me/detail")
    public ResponseEntity<?> getMyInfoDetail(
            @AuthenticationPrincipal JwtUserDetails jwtUserDetails
    ) {
        if (jwtUserDetails == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        return ResponseEntity.ok(
                userService.getMyInfo(jwtUserDetails.getUserId())
        );
    }

    // 회원가입
    @PostMapping("/sign-up")
    public ResponseEntity<?> signup(
            @Valid @RequestBody SignupRequestDto requestDto
    ) {
        userService.signup(requestDto);
        return ResponseEntity.ok().build();
    }

    // 내 ID 조회
    @GetMapping("/me")
    public ResponseEntity<?> getMyInfo(
            @AuthenticationPrincipal JwtUserDetails userDetails
    ) {
        if (userDetails == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        return ResponseEntity.ok(userDetails.getUserId());
    }

    // 로그인
    @PostMapping("/login")
    public ResponseEntity<?> login(
            @RequestBody LoginRequestDto requestDto,
            HttpServletResponse response
    ) {
        LoginResponseDto loginUser = userService.login(requestDto, response);

        return ResponseEntity.ok(loginUser);
    }
}
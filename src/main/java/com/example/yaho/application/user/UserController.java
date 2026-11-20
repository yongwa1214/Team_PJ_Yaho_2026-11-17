package com.example.yaho.application.user;

import com.example.yaho.application.user.model.LoginRequestDto;
import com.example.yaho.application.user.model.LoginResponseDto;
import com.example.yaho.jwt.JwtProvider;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final JwtProvider jwtProvider;

    @PostMapping("/login")
    public ResponseEntity<LoginResponseDto> login(@RequestBody LoginRequestDto requestDto, HttpServletResponse response) {
        LoginResponseDto loginUser = userService.login(requestDto);

        response.addCookie(jwtProvider.createAccessTokenCookie(loginUser.getAccessToken()));
        response.addCookie(jwtProvider.createRefreshTokenCookie(loginUser.getRefreshToken()));

        return ResponseEntity.ok(loginUser);
    }
}
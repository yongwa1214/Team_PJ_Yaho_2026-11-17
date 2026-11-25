package com.example.yaho.application.user;

import com.example.yaho.application.user.model.LoginRequestDto;
import com.example.yaho.application.user.model.LoginResponseDto;
import com.example.yaho.application.user.model.SignupRequestDto;
import com.example.yaho.application.user.model.UserResponseDto;
import com.example.yaho.jwt.JwtProvider;
import com.example.yaho.jwt.JwtUserDetails;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final JwtProvider jwtProvider;

    @PostMapping("/login-detail")
    public ResponseEntity<UserResponseDto> loginDetail(
            @RequestBody LoginRequestDto requestDto,
            HttpServletResponse response
    ) {
        UserResponseDto responseDto = userService.loginDetail(requestDto, response);
        return ResponseEntity.ok(responseDto);
    }

    @GetMapping("/me/detail")
    public ResponseEntity<?> getMyInfoDetail(@AuthenticationPrincipal JwtUserDetails jwtUserDetails){
        return ResponseEntity.ok(userService.getMyInfo(jwtUserDetails.getUserId()));
    }

    @PostMapping("/signup")
    public  ResponseEntity<?> signup(@RequestBody SignupRequestDto requestDto){
        userService.signup(requestDto);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/me")
    public ResponseEntity<?> getMyInfo(@AuthenticationPrincipal JwtUserDetails userDetails){
        return ResponseEntity.ok(userDetails.getUserId());
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequestDto requestDto, HttpServletResponse response) {
        LoginResponseDto loginUser = userService.login(requestDto, response);

        return ResponseEntity.ok(loginUser);
    }
}
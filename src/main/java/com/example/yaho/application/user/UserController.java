package com.example.yaho.application.user;

import com.example.yaho.application.user.model.LoginRequestDto;
import com.example.yaho.dto.LoginRequestDto;
import com.example.yaho.entity.user.Users;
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

    @PostMapping("/login")
    public ResponseEntity<Users> login(@RequestBody LoginRequestDto requestDto) {
        Users loginUser = userService.login(requestDto);
        return ResponseEntity.ok(loginUser);
    }
}
package com.example.yaho.application.user;

import com.example.yaho.application.user.model.LoginRequestDto;
import com.example.yaho.application.user.model.LoginResponseDto;
import com.example.yaho.entity.user.Users;
import com.example.yaho.jwt.JwtProvider;
import lombok.AllArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class UserService {
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtProvider jwtProvider;

    public LoginResponseDto login(LoginRequestDto requestDto) {
        Users user = userMapper.findByEmail(requestDto.getEmail());

        if (user == null) {
            throw new IllegalArgumentException("존재하지 않는 이메일입니다.");
        }

        if (Boolean.FALSE.equals(user.getStatus())) {
            throw new IllegalStateException("비활성화된 계정입니다.");
        }

        if (!passwordEncoder.matches(requestDto.getPassword(), user.getPassword())) {
            throw new IllegalArgumentException("비밀번호가 일치하지 않습니다.");
        }

        String subject = String.valueOf(user.getUserId());
        String accessToken = jwtProvider.createAccessToken(subject);
        String refreshToken = jwtProvider.createRefreshToken(subject);

        return new LoginResponseDto(user.getUserId(), accessToken, refreshToken);
    }

}

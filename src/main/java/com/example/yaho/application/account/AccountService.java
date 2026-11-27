package com.example.yaho.application.account;

import com.example.yaho.application.account.model.LoginRequestDto;
import com.example.yaho.application.account.model.LoginResponseDto;
import com.example.yaho.application.account.model.SignupRequestDto;
import com.example.yaho.application.account.model.AccountResponseDto;
import com.example.yaho.configuration.enumCode.model.user.EnumUserRole;
import com.example.yaho.entity.user.Users;
import com.example.yaho.jwt.JwtProvider;
import com.example.yaho.jwt.JwtUserDetails;
import jakarta.servlet.http.HttpServletResponse;
import lombok.AllArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class AccountService {
    private final AccountMapper accountMapper;
    private final AccountRepository accountRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtProvider jwtProvider;

    // 기존 login(...) 메서드는 그대로 유지

    // 새로 추가: 상세 유저 정보(AccountResponseDto)를 반환하는 로그인 메서드
    public AccountResponseDto loginDetail(LoginRequestDto requestDto, HttpServletResponse response) {
        Users user = accountMapper.findByEmail(requestDto.getEmail());
        JwtUserDetails jwtUserDetails = new JwtUserDetails(user.getUserId(),user.getRole());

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
        String accessToken = jwtProvider.createAccessToken(jwtUserDetails);
        String refreshToken = jwtProvider.createRefreshToken(jwtUserDetails);

        response.addCookie(jwtProvider.createAccessTokenCookie(accessToken));
        response.addCookie(jwtProvider.createRefreshTokenCookie(refreshToken));

        return AccountResponseDto.from(user);
    }

    public AccountResponseDto getMyInfo(Long userId){
        Users user = accountMapper.findById(userId);
        if(user == null){
            throw new IllegalArgumentException("존재하지 않는 사용자입니다.");
        }
        return AccountResponseDto.from(user);
    }

    public void signup(SignupRequestDto requestDto){
        if (accountMapper.findByEmail(requestDto.getEmail()) != null) {
            throw new IllegalArgumentException("이미 가입된 이메일입니다");
        }

//        String rawRole = requestDto.getRole().trim();
//        EnumUserRole role;
//        if ("사장".equals(rawRole)||"OWNE".equalsIgnoreCase(rawRole)){
//            role = EnumUserRole.OWNER;
//        } else if ("유저".equals(rawRole)||"USER".equalsIgnoreCase(rawRole)) {
//            role = EnumUserRole.USER;
//        }else {
//            throw new IllegalArgumentException("유효하지 않은 역할입니다: " + requestDto.getRole());
//        }

        Users user = Users.builder()
                .role(requestDto.getRole())// TODO: 프론트에서는 사장/유저로 넘어옴
                .name(requestDto.getName())
                .email(requestDto.getEmail())
                .password(passwordEncoder.encode(requestDto.getPassword()))
                .phone(requestDto.getPhone())
                .point(0)
                .status(true)
                .loginType("local")
                .build();
        //accountMapper.insertUser(user);
        accountRepository.save(user);
    }

    public LoginResponseDto login(LoginRequestDto requestDto, HttpServletResponse response) {
        Users user = accountMapper.findByEmail(requestDto.getEmail());
        JwtUserDetails jwtUserDetails = new JwtUserDetails(user.getUserId(), user.getRole());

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
        String accessToken = jwtProvider.createAccessToken(jwtUserDetails);
        String refreshToken = jwtProvider.createRefreshToken(jwtUserDetails);

        response.addCookie(jwtProvider.createAccessTokenCookie(accessToken));
        response.addCookie(jwtProvider.createRefreshTokenCookie(refreshToken));

        return new LoginResponseDto(
                user.getUserId(),
                user.getName(),
                user.getEmail(),
                user.getRole()
        );
    }

}

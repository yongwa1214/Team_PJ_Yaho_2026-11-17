package com.example.yaho.configuration.security.oauth;

import com.example.yaho.application.user.UserRepository;
import com.example.yaho.configuration.jwt.JwtProvider;
import com.example.yaho.configuration.jwt.JwtUserDetails;
import com.example.yaho.entity.user.Users;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class Oauth2AuthenticationSuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

    private final UserRepository userRepository;
    private final JwtProvider jwtProvider;
    private final ObjectMapper objectMapper;

    @Override
    public void onAuthenticationSuccess(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication
    ) throws IOException, ServletException {
        OAuth2User oAuth2User = (OAuth2User) authentication.getPrincipal();
        String email = (String) oAuth2User.getAttributes().get("email");

        Users user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("소셜 로그인 사용자를 찾을 수 없습니다."));

        JwtUserDetails jwtUserDetails = new JwtUserDetails(user.getUserId(), user.getRole());

        String accessToken = jwtProvider.createAccessToken(jwtUserDetails);
        String refreshToken = jwtProvider.createRefreshToken(jwtUserDetails);

        response.addCookie(jwtProvider.createAccessTokenCookie(accessToken));
        response.addCookie(jwtProvider.createRefreshTokenCookie(refreshToken));

        response.setStatus(HttpServletResponse.SC_OK);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(objectMapper.writeValueAsString(Map.of(
                "userId", user.getUserId(),
                "email", user.getEmail(),
                "name", user.getName(),
                "role", user.getRole().name()
        )));
    }
}

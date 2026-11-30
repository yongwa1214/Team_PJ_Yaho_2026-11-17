
package com.example.yaho.configuration.security;

import com.example.yaho.configuration.jwt.TokenAuthenticationFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.*;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;

import java.util.Collections;

/*
@Configuration - bean 등록, Bean 메소드가 있다.
Bean 메소드는 무조건 싱글톤으로 처리된다.
*/
@Configuration
@RequiredArgsConstructor
public class WebSecurityConfiguration {

    private final TokenAuthenticationFilter tokenAuthenticationFilter;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        return http.sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                .httpBasic(httpBasicSpec -> httpBasicSpec.disable())
                .formLogin(formLoginSpec -> formLoginSpec.disable())
                .csrf(csrfSpec -> csrfSpec.disable())
                .cors(corsConfigurer ->
                        corsConfigurer.configurationSource(corsConfigurationSource()))

                // 인증 및 인가 처리
                .authorizeHttpRequests(req -> req

                        // 기존 로그인 필수 API
                        .requestMatchers("/api/v1/yaho/users/me").authenticated()
                        .requestMatchers("/api/v1/yaho/sse/users/connect").authenticated()

                        // 가게 관리 API (로그인 필수)
                        .requestMatchers("/store/info").authenticated()
                        .requestMatchers("/store/event").authenticated()

                        // 즐겨찾기 API (로그인 필수)
                        .requestMatchers("/favorite").authenticated()

                        // 음식점 검색 및 카테고리 조회 (로그인 불필요)
                        .requestMatchers("/store/search").permitAll()
                        .requestMatchers("/store/category").permitAll()

                        // 지도 주소 검색 (로그인 불필요)
                        .requestMatchers("/map/search").permitAll()

                        // 나머지 API는 기존 설정 유지
                        .anyRequest().permitAll()
                )

                // JWT 필터
                .addFilterBefore(
                        tokenAuthenticationFilter,
                        UsernamePasswordAuthenticationFilter.class
                )

                .build();
    }

    // CORS 설정
    CorsConfigurationSource corsConfigurationSource() {
        return request -> {
            CorsConfiguration config = new CorsConfiguration();
            config.setAllowedHeaders(Collections.singletonList("*"));
            config.setAllowedMethods(Collections.singletonList("*"));
            config.setAllowedOriginPatterns(Collections.singletonList("*"));
            config.setAllowCredentials(true);
            return config;
        };
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}

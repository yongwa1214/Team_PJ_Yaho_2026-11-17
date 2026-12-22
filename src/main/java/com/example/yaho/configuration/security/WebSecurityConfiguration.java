package com.example.yaho.configuration.security;

import com.example.yaho.configuration.jwt.TokenAuthenticationFilter;
import com.example.yaho.configuration.security.oauth.MyOauth2UserService;
import com.example.yaho.configuration.security.oauth.MyOidcUserService;
import com.example.yaho.configuration.security.oauth.Oauth2AuthenticationFailureHandler;
import com.example.yaho.configuration.security.oauth.Oauth2AuthenticationSuccessHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.*;
import org.springframework.security.oauth2.client.oidc.authentication.OidcIdTokenDecoderFactory;
import org.springframework.security.oauth2.client.registration.ClientRegistration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoderFactory;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;

import java.util.Collections;

/*
@Configuration - bean 등록, Bean 메소드가 있다.
Bean 메소드는 무조건 싱글톤으로 처리된다.

이 클래스 건드리지 마세요
 */
@Configuration
@RequiredArgsConstructor
public class WebSecurityConfiguration {

    private final TokenAuthenticationFilter tokenAuthenticationFilter;
//    private final TokenAuthenticationEntryPoint tokenAuthenticationEntryPoint;
//
//    private final Oauth2AuthenticationRequestBasedOnCookieRepository repository;
    private final Oauth2AuthenticationSuccessHandler authenticationSuccessHandler;
    private final Oauth2AuthenticationFailureHandler authenticationFailureHandler;
    private final MyOauth2UserService myOauth2UserService;
    private final MyOidcUserService myOidcUserService;
//    private final ConstOAuth2 constOAuth2;

    //Bean 메소드
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        //람다식
        return http.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED)) // OAuth 로그인 요청 상태를 콜백까지 보관하기 위해 필요한 경우 세션을 사용한다.
                .httpBasic(httpBasicSpec -> httpBasicSpec.disable()) //시큐리티가 제공해주는 인증 처리 -> 사용 안 함
                .formLogin(formLoginSpec -> formLoginSpec.disable()) //시큐리티가 제공해주는 인증 처리 -> 사용 안 함
                .csrf(csrfSpec -> csrfSpec.disable()) // BE - csrf라는 공격이 있는데 공격을 막는 것이 기본으로 활성화 되어 있는데
                // 세션을 이용한 공격이다. 세션을 어차피 안 쓰니까 비활성화
                .cors(corsConfigurer -> corsConfigurer.configurationSource(corsConfigurationSource())) // ⭐️⭐️⭐️

                //인증인가 처리
                .authorizeHttpRequests(req -> req
                        .requestMatchers("/api/v1/yaho/users/me/**").authenticated()
                        .requestMatchers("/api/v1/yaho/sse/users/connect").authenticated()
                        .anyRequest().permitAll()
                )
                //.addFilterBefore(tokenAuthenticationFilter, LogoutFilter.class)

                // 아래는 JWT
                .addFilterBefore(tokenAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)

//              // 아래는 소셜로그인
                .oauth2Login(oauth2 -> oauth2
//                        .authorizationEndpoint( auth -> auth.baseUri(constOAuth2.baseUri)
//                                        .authorizationRequestRepository(repository)
//                                )
//                                .redirectionEndpoint( redirection -> redirection.baseUri(constOAuth2.redirectionBaseUri) )
                                .userInfoEndpoint(userInfo -> userInfo
                                        .userService(myOauth2UserService)
                                        .oidcUserService(myOidcUserService))
                                .successHandler( authenticationSuccessHandler )
                                .failureHandler( authenticationFailureHandler )
                )
//                .addFilterBefore(new Oauth2AuthenticationCheckRedirectUriFilter(constOAuth2), OAuth2AuthorizationRequestRedirectFilter.class)
//                //.logout(logout -> logout.logoutUrl("/api/user/sign-out").deleteCookies("JSESSIONID", "Authorization", "RefreshToken"))
//                .exceptionHandling(e -> e.authenticationEntryPoint(tokenAuthenticationEntryPoint))
                .build();
    }


    // ⭐️ CORS 설정
    CorsConfigurationSource corsConfigurationSource() {
        return request -> {
            CorsConfiguration config = new CorsConfiguration();
            config.setAllowedHeaders(Collections.singletonList("*"));
            config.setAllowedMethods(Collections.singletonList("*"));
            config.setAllowedOriginPatterns(Collections.singletonList("*")); // ⭐️ 허용할 origin
            config.setAllowCredentials(true);
            return config;
        };
    }

    @Bean
    public PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(); }

    @Bean
    public JwtDecoderFactory<ClientRegistration> idTokenDecoderFactory() {
        OidcIdTokenDecoderFactory factory = new OidcIdTokenDecoderFactory();
        factory.setJwsAlgorithmResolver(clientRegistration ->
                "line".equals(clientRegistration.getRegistrationId())
                        ? MacAlgorithm.HS256
                        : SignatureAlgorithm.RS256
        );
        return factory;
    }

}

package com.example.yaho.configuration.security;

import com.example.yaho.configuration.enumCode.model.user.EnumUserRole;
import com.example.yaho.jwt.TokenAuthenticationFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.*;
import org.springframework.http.HttpMethod;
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
@Configuration - bean ・ｱ・・ Bean ・肥・・懋ｰ ・壱共.
Bean ・肥・・罹株 ・ｴ・ｰ・ｴ ・ｱ・奝､・ｼ・・・俯ｦｬ・罹共.
 */
@Configuration
@RequiredArgsConstructor
public class WebSecurityConfiguration {

    private final TokenAuthenticationFilter tokenAuthenticationFilter;
//    private final TokenAuthenticationEntryPoint tokenAuthenticationEntryPoint;
//
//    private final Oauth2AuthenticationRequestBasedOnCookieRepository repository;
//    private final Oauth2AuthenticationSuccessHandler authenticationSuccessHandler;
//    private final Oauth2AuthenticationFailureHandler authenticationFailureHandler;
//    private final MyOauth2UserService myOauth2UserService;
//    private final ConstOAuth2 constOAuth2;

    //Bean ・肥・・・
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        //・誤共・・
        return http.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)) //security・ session・・・ｬ・ｩ﨑們ｧ ・危株・､.
                .httpBasic(httpBasicSpec -> httpBasicSpec.disable()) //・懦＄・ｬ寀ｰ・ ・懋ｳｵ﨑ｴ・ｼ・・・ｸ・・・俯ｦｬ -> ・ｬ・ｩ ・・﨑ｨ
                .formLogin(formLoginSpec -> formLoginSpec.disable()) //・懦＄・ｬ寀ｰ・ ・懋ｳｵ﨑ｴ・ｼ・・・ｸ・・・俯ｦｬ -> ・ｬ・ｩ ・・﨑ｨ
                .csrf(csrfSpec -> csrfSpec.disable()) // BE - csrf・ｼ・・・ｵ・ｩ・ｴ ・壱株・ｰ ・ｵ・ｩ・・・雅株 ・・擽 ・ｰ・ｸ・ｼ・・嶹懍┳嶹・・們牟 ・壱株・ｰ
                // ・ｸ・們揆 ・ｴ・ｩ﨑・・ｵ・ｩ・ｴ・､. ・ｸ・們揆 ・ｴ・ｨ嵓ｼ ・・・ｰ・一ｹ・・・劈・ｱ嶹・
                .cors(corsConfigurer -> corsConfigurer.configurationSource(corsConfigurationSource())) // 箝撰ｸ鞘ｭ撰ｸ鞘ｭ撰ｸ・

                //・ｸ・晧攤・ ・俯ｦｬ
                .authorizeHttpRequests(req -> req
                        .requestMatchers("/api/v1/yaho/accounts/me").authenticated()
                        .anyRequest().permitAll()
                )
                //.addFilterBefore(tokenAuthenticationFilter, LogoutFilter.class)

                // ・・椈・・JWT
                .addFilterBefore(tokenAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)

//              // ・・椈・・・護・・懋ｷｸ・ｸ
//                .oauth2Login(oauth2 -> oauth2.authorizationEndpoint( auth -> auth.baseUri(constOAuth2.baseUri)
//                                        .authorizationRequestRepository(repository)
//                                )
//                                .redirectionEndpoint( redirection -> redirection.baseUri(constOAuth2.redirectionBaseUri) )
//                                .userInfoEndpoint( userInfo -> userInfo.userService(myOauth2UserService) )
//                                .successHandler( authenticationSuccessHandler )
//                                .failureHandler( authenticationFailureHandler )
//                )
//                .addFilterBefore(new Oauth2AuthenticationCheckRedirectUriFilter(constOAuth2), OAuth2AuthorizationRequestRedirectFilter.class)
//                //.logout(logout -> logout.logoutUrl("/api/user/sign-out").deleteCookies("JSESSIONID", "Authorization", "RefreshToken"))
//                .exceptionHandling(e -> e.authenticationEntryPoint(tokenAuthenticationEntryPoint))
                .build();
    }


    // 箝撰ｸ・CORS ・､・・
    CorsConfigurationSource corsConfigurationSource() {
        return request -> {
            CorsConfiguration config = new CorsConfiguration();
            config.setAllowedHeaders(Collections.singletonList("*"));
            config.setAllowedMethods(Collections.singletonList("*"));
            config.setAllowedOriginPatterns(Collections.singletonList("*")); // 箝撰ｸ・嵭溢圸﨑 origin
            config.setAllowCredentials(true);
            return config;
        };
    }

    @Bean
    public PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(); }

}

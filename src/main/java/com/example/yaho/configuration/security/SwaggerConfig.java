package com.example.yaho.configuration.security;

import com.example.yaho.configuration.constants.ConstJwt;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

// API별 설명과 예시는 com.example.yaho.swagger 패키지의 XxxDocs 인터페이스에서 관리한다.
@Configuration
public class SwaggerConfig {

    private static final String DESCRIPTION = """
            Yaho 배달/픽업 주문 서비스 API

            **로그인 방법**
            - `회원 - 공통`의 로그인 API를 실행하면 `access-token` 쿠키가 브라우저에 저장되고, 이후 요청에 자동으로 포함됩니다.
            - 토큰은 HttpOnly 쿠키로만 전달되므로 Authorize 버튼에 값을 넣어도 적용되지 않습니다.
            - access-token은 15분 뒤 만료됩니다. 만료되면 토큰 재발급 API를 실행하세요.

            **에러 응답**
            - 별도 표시가 없으면 `{"message": "에러 메시지"}` 형식입니다.
            - 값이 null인 필드는 응답에서 제외됩니다.
            - `/users/me/**`와 `/sse/users/connect`는 로그인하지 않으면 401 대신 로그인 페이지로 이동(302)합니다.
            
            **로그인 계정**
            - User: user@example.com
            - Owner: owner@example.com
            
            - 비밀번호는: aaaa1234!
            """;

    @Bean
    public OpenAPI openAPI(ConstJwt constJwt) {
        String cookieSchemeName = "cookieAuth";

        // 서버는 Authorization 헤더가 아니라 access-token 쿠키에서 JWT를 읽는다.
        Components components = new Components()
                .addSecuritySchemes(cookieSchemeName, new SecurityScheme()
                        .name(constJwt.getAccessTokenCookieName())
                        .type(SecurityScheme.Type.APIKEY)
                        .in(SecurityScheme.In.COOKIE)
                        .description("로그인 API를 실행하면 자동으로 설정됩니다. 여기에 직접 입력할 필요가 없습니다."));

        return new OpenAPI()
                .info(new Info()
                        .title("Yaho API")
                        .description(DESCRIPTION)
                        .version("v1.0.0"))
                .addSecurityItem(new SecurityRequirement().addList(cookieSchemeName))
                .components(components);
    }
}

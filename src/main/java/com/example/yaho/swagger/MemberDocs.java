package com.example.yaho.swagger;

import com.example.yaho.application.member.model.MypageResponseDto;
import com.example.yaho.configuration.exception.ErrorCode;
import com.example.yaho.configuration.jwt.JwtUserDetails;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.springframework.http.ResponseEntity;

import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

// 마이페이지 API 문서
public interface MemberDocs {

    @Operation(tags = SwaggerTags.MEMBER_COMMON, summary = "마이페이지 요약 조회",
            description = "로그인한 사용자의 이름, 이메일, 전화번호, 포인트를 조회합니다. 로그인 방식(`loginType`)까지 필요하면 `GET /users/me/mypage`를 사용하세요.")
    @ApiResponse(responseCode = "200", description = "조회 성공", content = @Content(mediaType = APPLICATION_JSON_VALUE,
            schema = @Schema(implementation = MypageResponseDto.class),
            examples = @ExampleObject(value = """
                    {
                      "name": "홍길동",
                      "email": "user@example.com",
                      "phone": "010-1234-5678",
                      "point": 500
                    }""")))
    @ApiErrors(ErrorCode.LOGIN_REQUIRED)
    ResponseEntity<?> getMypage(JwtUserDetails userDetails);
}

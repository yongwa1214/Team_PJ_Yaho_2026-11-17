package com.example.yaho.swagger.docs;

import com.example.yaho.swagger.annotation.ApiErrors;
import com.example.yaho.swagger.constants.SwaggerTags;

import com.example.yaho.application.user.model.AccountResponseDto;
import com.example.yaho.application.user.model.EmailDuplicationRequestDto;
import com.example.yaho.application.user.model.EmailDuplicationResponseDto;
import com.example.yaho.application.user.model.LoginRequestDto;
import com.example.yaho.application.user.model.LoginResponseDto;
import com.example.yaho.application.user.model.SignupRequestDto;
import com.example.yaho.application.user.model.UpdateMyPageRequestDto;
import com.example.yaho.application.user.model.UpdatePasswordRequestDto;
import com.example.yaho.application.user.model.UserAddressRequestDto;
import com.example.yaho.application.user.model.UserAddressResponseDto;
import com.example.yaho.configuration.exception.ErrorCode;
import com.example.yaho.configuration.jwt.JwtUserDetails;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.ResponseEntity;

import java.util.List;

import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

// 회원 API 문서 (유저, 사장 공통)
public interface UserDocs {

    // 가입, 로그인
    @Operation(tags = SwaggerTags.ACCOUNT_COMMON, summary = "회원가입",
            description = """
                    유저 또는 사장으로 가입합니다.
                    - `role`: 유저 또는 사장
                    - `password`: 8~20자, 영문/숫자/특수문자를 각각 1자 이상 포함
                    - `phone`: 010-1234-5678 형식
                    """,
            requestBody = @RequestBody(required = true, content = @Content(mediaType = APPLICATION_JSON_VALUE,
                    schema = @Schema(implementation = SignupRequestDto.class),
                    examples = {
                            @ExampleObject(name = "유저 가입", value = """
                                    {
                                      "role": "유저",
                                      "name": "홍길동",
                                      "email": "user@example.com",
                                      "password": "password1!",
                                      "phone": "010-1234-5678"
                                    }"""),
                            @ExampleObject(name = "사장 가입", value = """
                                    {
                                      "role": "사장",
                                      "name": "김사장",
                                      "email": "owner@example.com",
                                      "password": "password1!",
                                      "phone": "010-8765-4321"
                                    }""")
                    })))
    @SecurityRequirements
    @ApiResponse(responseCode = "200", description = "가입 성공 (응답 본문 없음)", content = @Content)
    @ApiErrors(badRequest = {
            "역할은 필수입니다.",
            "이름은 필수입니다.",
            "이메일은 필수입니다.",
            "이메일 형식이 올바르지 않습니다.",
            "비밀번호는 필수입니다.",
            "비밀번호는 8~20자이며 영문, 숫자, 특수문자를 각각 1자 이상 포함해야 합니다.",
            "전화번호는 필수입니다.",
            "전화번호는 3자리-4자리-4자리 숫자 형식이어야 합니다.",
            "이미 가입된 이메일입니다"
    })
    ResponseEntity<?> signup(SignupRequestDto requestDto);

    @Operation(tags = SwaggerTags.ACCOUNT_COMMON, summary = "이메일 중복 확인",
            description = "가입하려는 이메일을 사용할 수 있는지 확인합니다. 결과는 `email` 필드에 `사용가능` 또는 `중복`으로 내려갑니다.",
            requestBody = @RequestBody(required = true, content = @Content(mediaType = APPLICATION_JSON_VALUE,
                    schema = @Schema(implementation = EmailDuplicationRequestDto.class),
                    examples = @ExampleObject(value = """
                            {
                              "email": "user@example.com"
                            }"""))))
    @SecurityRequirements
    @ApiResponse(responseCode = "200", description = "확인 성공", content = @Content(mediaType = APPLICATION_JSON_VALUE,
            schema = @Schema(implementation = EmailDuplicationResponseDto.class),
            examples = {
                    @ExampleObject(name = "사용 가능", value = """
                            {
                              "email": "사용가능"
                            }"""),
                    @ExampleObject(name = "중복", value = """
                            {
                              "email": "중복"
                            }""")
            }))
    ResponseEntity<?> checkEmailDuplication(EmailDuplicationRequestDto requestDto);

    @Operation(tags = SwaggerTags.ACCOUNT_COMMON, summary = "로그인",
            description = "이메일과 비밀번호로 로그인합니다. 성공하면 `access-token`(15분)과 `refresh-token`(15일)이 HttpOnly 쿠키로 저장됩니다. Swagger에서 로그인이 필요한 API를 쓰려면 먼저 실행하세요.",
            requestBody = @RequestBody(required = true, content = @Content(mediaType = APPLICATION_JSON_VALUE,
                    schema = @Schema(implementation = LoginRequestDto.class),
                    examples = @ExampleObject(value = """
                            {
                              "email": "user@example.com",
                              "password": "password1!"
                            }"""))))
    @SecurityRequirements
    @ApiResponse(responseCode = "200", description = "로그인 성공", content = @Content(mediaType = APPLICATION_JSON_VALUE,
            schema = @Schema(implementation = LoginResponseDto.class),
            examples = @ExampleObject(value = """
                    {
                      "userId": 3,
                      "name": "홍길동",
                      "email": "user@example.com",
                      "role": "유저"
                    }""")))
    @ApiErrors(badRequest = {"존재하지 않는 이메일입니다.", "비밀번호가 일치하지 않습니다."})
    ResponseEntity<?> login(LoginRequestDto requestDto, HttpServletResponse response);

    @Operation(tags = SwaggerTags.ACCOUNT_COMMON, summary = "로그아웃",
            description = "`access-token`과 `refresh-token` 쿠키를 삭제합니다.")
    @SecurityRequirements
    @ApiResponse(responseCode = "200", description = "로그아웃 성공 (응답 본문 없음)", content = @Content)
    ResponseEntity<?> logout(HttpServletResponse response);

    @Operation(tags = SwaggerTags.ACCOUNT_COMMON, summary = "토큰 재발급",
            description = "`refresh-token` 쿠키로 `access-token`을 다시 발급합니다. 요청 본문은 없습니다.")
    @SecurityRequirements
    @ApiResponse(responseCode = "200", description = "재발급 성공. 새 access-token이 쿠키로 저장됨 (응답 본문 없음)", content = @Content)
    @ApiResponse(responseCode = "401", description = "리프레시 토큰이 없거나 유효하지 않음",
            content = @Content(mediaType = "application/problem+json", examples = @ExampleObject(value = """
                    {
                      "detail": "유효하지 않은 리프레시 토큰입니다.",
                      "instance": "/api/v1/yaho/users/reissue",
                      "status": 401,
                      "title": "Unauthorized"
                    }""")))
    ResponseEntity<?> reissue(HttpServletRequest request, HttpServletResponse response);

    // 내 정보
    @Operation(tags = SwaggerTags.ACCOUNT_COMMON, summary = "내 정보 조회",
            description = "로그인한 사용자의 정보를 조회합니다. `loginType`은 일반, 구글, LINE 중 하나입니다.")
    @ApiResponse(responseCode = "200", description = "조회 성공", content = @Content(mediaType = APPLICATION_JSON_VALUE,
            schema = @Schema(implementation = AccountResponseDto.class),
            examples = @ExampleObject(value = """
                    {
                      "name": "홍길동",
                      "email": "user@example.com",
                      "phone": "010-1234-5678",
                      "point": 500,
                      "loginType": "일반"
                    }""")))
    @ApiErrors(badRequest = "존재하지 않는 사용자입니다.")
    ResponseEntity<?> getMyInfoDetail(JwtUserDetails jwtUserDetails);

    @Operation(tags = SwaggerTags.ACCOUNT_COMMON, summary = "내 정보 수정",
            description = "이름과 전화번호를 수정합니다. 이름은 20자 이내, 전화번호는 하이픈 없이 8~15자리 숫자입니다.",
            requestBody = @RequestBody(required = true, content = @Content(mediaType = APPLICATION_JSON_VALUE,
                    schema = @Schema(implementation = UpdateMyPageRequestDto.class),
                    examples = @ExampleObject(value = """
                            {
                              "name": "홍길동",
                              "phone": "01012345678"
                            }"""))))
    @ApiResponse(responseCode = "200", description = "수정 성공 (응답 본문 없음)", content = @Content)
    @ApiErrors(value = ErrorCode.LOGIN_REQUIRED, badRequest = {
            "이름은 필수입니다.",
            "이름은 20자 이내로 입력해주세요.",
            "전화번호는 필수입니다.",
            "전화번호는 하이픈 없이 8~15자리 숫자로 입력해주세요.",
            "존재하지 않는 사용자입니다.",
            "이미 사용 중인 전화번호입니다."
    })
    ResponseEntity<Void> updateMyPage(JwtUserDetails jwtUserDetails, UpdateMyPageRequestDto requestDto);

    @Operation(tags = SwaggerTags.ACCOUNT_COMMON, summary = "비밀번호 변경",
            description = "기존 비밀번호를 확인한 뒤 새 비밀번호로 바꿉니다. 새 비밀번호는 8~20자이며 영문, 숫자, 특수문자를 각각 1자 이상 포함해야 합니다.",
            requestBody = @RequestBody(required = true, content = @Content(mediaType = APPLICATION_JSON_VALUE,
                    schema = @Schema(implementation = UpdatePasswordRequestDto.class),
                    examples = @ExampleObject(value = """
                            {
                              "currentPassword": "password1!",
                              "newPassword": "newPassword2@",
                              "confirmNewPassword": "newPassword2@"
                            }"""))))
    @ApiResponse(responseCode = "200", description = "변경 성공 (응답 본문 없음)", content = @Content)
    @ApiErrors(badRequest = {
            "로그인이 필요한 요청입니다.",
            "기존 비밀번호는 필수입니다.",
            "새 비밀번호는 필수입니다.",
            "새 비밀번호 확인은 필수입니다.",
            "새 비밀번호는 8~20자이며 영문, 숫자, 특수문자를 각각 1자 이상 포함해야 합니다.",
            "존재하지 않는 사용자입니다.",
            "새 비밀번호와 새 비밀번호 확인이 일치하지 않습니다.",
            "기존 비밀번호가 일치하지 않습니다.",
            "기존 비밀번호와 동일하게 변경할 수 없습니다."
    })
    ResponseEntity<?> updatePassword(JwtUserDetails jwtUserDetails, UpdatePasswordRequestDto requestDto);

    // 주소
    @Operation(tags = SwaggerTags.ACCOUNT_COMMON, summary = "내 주소 목록 조회",
            description = "저장한 주소를 기본 주소, 최근 사용순으로 조회합니다.")
    @ApiResponse(responseCode = "200", description = "조회 성공", content = @Content(mediaType = APPLICATION_JSON_VALUE,
            array = @ArraySchema(schema = @Schema(implementation = UserAddressResponseDto.class)),
            examples = @ExampleObject(value = """
                    [
                      {
                        "addressId": 4,
                        "postcode": "160-0023",
                        "address": "도쿄도 신주쿠구 니시신주쿠 2-8-1",
                        "addressDetail": "301호",
                        "isDefault": true,
                        "usedAt": "2026-12-24T12:30:00"
                      }
                    ]""")))
    ResponseEntity<List<UserAddressResponseDto>> getAddresses(JwtUserDetails jwtUserDetails);

    @Operation(tags = SwaggerTags.ACCOUNT_COMMON, summary = "주소 추가",
            description = "새 주소를 저장합니다. `isDefault`가 true이면 기존 기본 주소는 해제됩니다.",
            requestBody = @RequestBody(required = true, content = @Content(mediaType = APPLICATION_JSON_VALUE,
                    schema = @Schema(implementation = UserAddressRequestDto.class),
                    examples = @ExampleObject(value = """
                            {
                              "postcode": "160-0023",
                              "address": "도쿄도 신주쿠구 니시신주쿠 2-8-1",
                              "addressDetail": "301호",
                              "isDefault": true
                            }"""))))
    @ApiResponse(responseCode = "201", description = "추가 성공 (응답 본문 없음)", content = @Content)
    @ApiErrors(badRequest = {"우편번호는 필수입니다.", "주소는 필수입니다.", "상세 주소는 필수입니다."})
    ResponseEntity<Void> addAddress(JwtUserDetails jwtUserDetails, UserAddressRequestDto requestDto);

    @Operation(tags = SwaggerTags.ACCOUNT_COMMON, summary = "주소 수정",
            description = "내 주소 하나를 수정합니다. `isDefault`가 true이면 기존 기본 주소는 해제됩니다.",
            requestBody = @RequestBody(required = true, content = @Content(mediaType = APPLICATION_JSON_VALUE,
                    schema = @Schema(implementation = UserAddressRequestDto.class),
                    examples = @ExampleObject(value = """
                            {
                              "postcode": "160-0023",
                              "address": "도쿄도 신주쿠구 니시신주쿠 2-8-1",
                              "addressDetail": "502호",
                              "isDefault": false
                            }"""))))
    @ApiResponse(responseCode = "200", description = "수정 성공 (응답 본문 없음)", content = @Content)
    @ApiErrors(badRequest = {
            "우편번호는 필수입니다.",
            "주소는 필수입니다.",
            "상세 주소는 필수입니다.",
            "해당 주소가 존재하지 않습니다."
    })
    ResponseEntity<Void> updateAddress(JwtUserDetails jwtUserDetails,
                                       @Parameter(description = "주소 ID", example = "4") Long addressId,
                                       UserAddressRequestDto requestDto);

    @Operation(tags = SwaggerTags.ACCOUNT_COMMON, summary = "주소 삭제",
            description = "내 주소 하나를 삭제합니다. 기본 주소를 삭제하면 가장 최근에 사용한 주소가 새 기본 주소가 됩니다.")
    @ApiResponse(responseCode = "204", description = "삭제 성공 (응답 본문 없음)", content = @Content)
    @ApiErrors(badRequest = "해당 주소가 존재하지 않습니다.")
    ResponseEntity<Void> deleteAddress(JwtUserDetails jwtUserDetails,
                                       @Parameter(description = "주소 ID", example = "4") Long addressId);
}

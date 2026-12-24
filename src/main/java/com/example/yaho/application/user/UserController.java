package com.example.yaho.application.user;

import com.example.yaho.application.user.model.*;
import com.example.yaho.configuration.exception.BusinessException;
import com.example.yaho.configuration.exception.ErrorCode;
import com.example.yaho.configuration.jwt.JwtProvider;
import com.example.yaho.configuration.jwt.JwtUserDetails;
import com.example.yaho.swagger.docs.UserDocs;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController implements UserDocs {

    private final UserService userService;
    private final JwtProvider jwtProvider;

    /*로그인
    * 회원가입, 로그인기능, 로그아웃, 엑세스토큰 재발행인데 리프레쉬토큰이 유효할때만
    * 회원가입할때 사장이랑 유저 구분하기
    * 백앤드 : User, OWNER
    * db저장값 : "01", "02"
    * 프론트 : 사장, 유저


    *로그인
    * 유저 로그인하면 넘어오는 값이 필요.
    * 이메일 벨리데이션
    * 벨리데이션 거는데 일반적인 비밀번호 설정에 다 포함
    * 전화번호 길이설정 숫자에 ㄷ
    * 벨리데이션 앞에 3자 4자 그리고 2번째는통상적인거 3번째 4자리 고정

    *내정보
    * 보기, 수정, 비밀번호 변경
    * 엑세스 토큰 검증하기
    * 내정보보기 (마이페이지)

    */

    @PutMapping("/password")
    public ResponseEntity<?> updatePassword(
            @AuthenticationPrincipal JwtUserDetails jwtUserDetails,
            @Valid @RequestBody UpdatePasswordRequestDto requestDto){
        if (jwtUserDetails == null){
            throw new IllegalArgumentException("로그인이 필요한 요청입니다.");
        }

        userService.updatePassword(jwtUserDetails.getUserId(), requestDto);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/mypage")
    public ResponseEntity<Void> updateMyPage(
            @AuthenticationPrincipal JwtUserDetails jwtUserDetails,
            @Valid @RequestBody UpdateMyPageRequestDto requestDto) {
        if (jwtUserDetails == null) {
            throw new BusinessException(ErrorCode.LOGIN_REQUIRED);
        }
        userService.updateMyPage(jwtUserDetails.getUserId(), requestDto);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/me/addresses")
    public ResponseEntity<Void> addAddress(
            @AuthenticationPrincipal JwtUserDetails jwtUserDetails,
            @Valid @RequestBody UserAddressRequestDto requestDto) {
        userService.addAddress(jwtUserDetails.getUserId(), requestDto);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @GetMapping("/me/addresses")
    public ResponseEntity<List<UserAddressResponseDto>> getAddresses(
            @AuthenticationPrincipal JwtUserDetails jwtUserDetails) {
        return ResponseEntity.ok(userService.getAddresses(jwtUserDetails.getUserId()));
    }

    @PutMapping("/me/addresses/{addressId}")
    public ResponseEntity<Void> updateAddress(
            @AuthenticationPrincipal JwtUserDetails jwtUserDetails,
            @PathVariable Long addressId,
            @Valid @RequestBody UserAddressRequestDto requestDto) {
        userService.updateAddress(jwtUserDetails.getUserId(), addressId, requestDto);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/me/addresses/{addressId}")
    public ResponseEntity<Void> deleteAddress(
            @AuthenticationPrincipal JwtUserDetails jwtUserDetails,
            @PathVariable Long addressId) {
        userService.deleteAddress(jwtUserDetails.getUserId(), addressId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/logout")
    public ResponseEntity<?> logout(HttpServletResponse response) {
        userService.logout(response);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/reissue")
    public ResponseEntity<?> reissue(
        HttpServletRequest request,
        HttpServletResponse response
    ){
        userService.reissue(request,response);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/email-duplication")
    public ResponseEntity<?> checkEmailDuplication(@RequestBody EmailDuplicationRequestDto requestDto) {
        String status = userService.checkEmailDuplication(requestDto.getEmail());
        EmailDuplicationResponseDto responseDto = new EmailDuplicationResponseDto(status);
        return ResponseEntity.ok(responseDto);
    }


    @GetMapping("/me/mypage")
    public ResponseEntity<?> getMyInfoDetail(@AuthenticationPrincipal JwtUserDetails jwtUserDetails){
        return ResponseEntity.ok(userService.getMyInfo(jwtUserDetails.getUserId()));
    }

    @PostMapping("/sign-up")
    public ResponseEntity<?> signup(@Valid @RequestBody SignupRequestDto requestDto){
        userService.signup(requestDto);
        return ResponseEntity.ok().build();
    }


    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequestDto requestDto, HttpServletResponse response) {
        LoginResponseDto loginUser = userService.login(requestDto, response);

        return ResponseEntity.ok(loginUser);
    }
}

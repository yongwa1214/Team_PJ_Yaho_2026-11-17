package com.example.yaho.application.sse;

import com.example.yaho.application.store.StoreRepository;
import com.example.yaho.configuration.jwt.JwtUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@RestController
@RequestMapping("/sse")
@RequiredArgsConstructor
public class SseController {

    private final SseService sseService;
    private final StoreRepository storeRepository;

    // 가게 사장 SSE 연결 (로그인 및 가게 소유자 인증 필수)
    @GetMapping(
            value = "/stores/{storeId}/connect",
            produces = MediaType.TEXT_EVENT_STREAM_VALUE
    )
    public SseEmitter connectToStore(
            @PathVariable Long storeId,
            @AuthenticationPrincipal JwtUserDetails jwtUserDetails) {

        // 로그인 확인
        if (jwtUserDetails == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }

        Long userId = jwtUserDetails.getUserId();

        // 해당 가게의 소유자인지 확인
        boolean isOwner = storeRepository.existsByStoreIdAndUser_UserId(
                storeId,
                userId
        );

        if (!isOwner) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }

        return sseService.subscribeToStore(storeId);
    }

    // 사용자 SSE 연결 (로그인 필수)
    @GetMapping(
            value = "/users/connect",
            produces = MediaType.TEXT_EVENT_STREAM_VALUE
    )
    public SseEmitter connectToUser(
            @AuthenticationPrincipal JwtUserDetails jwtUserDetails) {

        // 로그인 확인
        if (jwtUserDetails == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }

        // 로그인한 본인의 ID로 SSE 연결
        Long userId = jwtUserDetails.getUserId();

        return sseService.subscribeToUser(userId);
    }
}
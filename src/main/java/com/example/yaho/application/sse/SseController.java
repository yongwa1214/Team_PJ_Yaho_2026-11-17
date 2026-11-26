package com.example.yaho.application.sse;

import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

/*
* 주문 -> 가게 알림을 위한 sse 설정
* SSE 플로우
* 프론트에서 SSE 연결 요청 -> 백엔드 연결 SseEmitter생성
* -> 이후 이벤트가 발생하면 백엔드에서 프론트로 전송 (emitter.send())
* */
@RestController
@RequestMapping("/sse")
@RequiredArgsConstructor
public class SseController {

    private final SseService sseService;

    /**
     * 특정 가게의 SSE 알림 연결을 여는 역할을 한다.
     * 프론트에서 이쪽으로 SSE 연결 요청이 들어온다.
     * SseEmitter: 서버가 연결을 유지하면서 이벤트 반환 가능
     * 응답형식은 TEXT_EVENT_STREAM_VALUE
     * */
    @GetMapping(value = "/stores/{storeId}/connect"
            , produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter connectToStore(@PathVariable Long storeId) {
        //TODO: store 검증 로그인한 유저id가 해당 가게가 맞는지 체크 해야함

        return sseService.subscribeToStore(storeId);
    }


    /*
    고객 쪽에도 주문 접수,처리 상태 알림을 보내기 위해 엔드포인트 생성
    */
    // TODO: 로그인 검증 @AuthenticationPrincipal
    @GetMapping(value = "/users/connect"
            , produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter connectToUser() {
//        if (userDetails == null) {
//            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
//        }
        //TODO: 유저 아이디 던져주기
        return sseService.subscribeToUser(1L);
    }
}

package com.example.yaho.application.sse;

import com.example.yaho.application.sse.model.SseNotificationDto;
import com.example.yaho.application.store.StoreRepository;
import com.example.yaho.configuration.enumCode.model.sse.SseEventType;
import com.example.yaho.configuration.enumCode.model.user.EnumUserRole;
import com.example.yaho.configuration.exception.BusinessException;
import com.example.yaho.configuration.exception.ErrorCode;
import com.example.yaho.configuration.jwt.JwtUserDetails;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/*
 * SSE처리할 것
 * - 주문 접수 owner
 * - 주문 상태 승인/거부 user
 * - 주문 취소 owner
 *
 * 타임아웃이 없으므로 ping을 보내 연결을 체크
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SseService {

    private final StoreRepository storeRepository;

    // 타임아웃 및 스케츌러 타임 설정
    private static final long NO_TIMEOUT = 0L; // 타임아웃 설정 x
    private static final long HEARTBEAT_INTERVAL = 30_000L; // 30초

    // 대상별 SSE 연결 목록
    // 멀티 환경 지원을 위해 CopyOnWriteArrayList로 관리
    private final Map<Long, CopyOnWriteArrayList<SseEmitter>> emittersByStore = new ConcurrentHashMap<>();
    private final Map<Long, CopyOnWriteArrayList<SseEmitter>> emittersByUser = new ConcurrentHashMap<>();

    // 연결 진입처리
    // 사장 로그인 후 가게 알림 연결. 로그인과 사장 권한은 여기서 직접 확인한다.
    public SseEmitter subscribeToStore(Long storeId, JwtUserDetails jwtUserDetails) {
        if (jwtUserDetails == null) {
            throw new BusinessException(ErrorCode.LOGIN_REQUIRED);
        }
        if (!EnumUserRole.OWNER.equals(jwtUserDetails.getRole())) {
            throw new BusinessException(ErrorCode.ACCESS_DENIED);
        }
        // 남의 가게는 존재 여부를 숨기려고 STORE_NOT_FOUND로 응답한다.
        if (!storeRepository.existsByStoreIdAndUser_UserId(storeId, jwtUserDetails.getUserId())) {
            throw new BusinessException(ErrorCode.STORE_NOT_FOUND);
        }
        return subscribe(EnumUserRole.OWNER, storeId);
    }

    // 결제 완료 후 유저 알림 연결. 구독 대상은 토큰의 로그인 사용자다.
    public SseEmitter subscribeToUser(JwtUserDetails jwtUserDetails) {
        if (jwtUserDetails == null) {
            throw new BusinessException(ErrorCode.LOGIN_REQUIRED);
        }
        return subscribe(EnumUserRole.USER, jwtUserDetails.getUserId());
    }

    // 프론트 -> 백으로 연결 요청 시 실행되는 메소드
    private SseEmitter subscribe(EnumUserRole recipientType, Long recipientId) {
        SseEmitter emitter = new SseEmitter(NO_TIMEOUT);

        // 해당 대상의 emitter 목록을 가져온다.
        // 있으면 해당 key의 공간을 가져오고 없으면 새로 생성
        CopyOnWriteArrayList<SseEmitter> emitters = getEmitters(recipientType)
                .computeIfAbsent(recipientId, ignored -> new CopyOnWriteArrayList<>());
        emitters.add(emitter);

        // 연결 종료 및 오류 발생 시 처리 규칙 등록
        // recipientType: store/user
        // recipientId: storeId/ userId
        // emitter: 각 list에 들어있는 emitter 객체

        // 연결 종료 정상처리
        emitter.onCompletion(() -> {
            log.info("SSE 연결 종료 {}:  {}", recipientType, recipientId);
            removeEmitter(recipientType, recipientId, emitter);
        });

        // 비동기 처리 중 에러 발생시 아래 실행
        emitter.onError(error -> {
            log.info("SSE connection error for {} {}: {}", recipientType, recipientId, error.getMessage());
            removeEmitter(recipientType, recipientId, emitter);
        });

        try {
            // 최초 연결이 성립했음을 프론트가 확인할 수 있도록 connected 이벤트를 보낸다.
            // 타입: 타입id
            emitter.send(SseEmitter.event()
                    .name(SseEventType.CONNECTED.name())
                    .data(Map.of("recipientType", recipientType.name().toLowerCase(), "recipientId", recipientId)));
        } catch (IOException | IllegalStateException exception) {
            // 최초 이벤트 전송이 실패한 연결은 목록에서 제거하고 오류로 종료한다.
            removeEmitter(recipientType, recipientId, emitter);
            emitter.completeWithError(exception);
        }
        return emitter;
    }

    /**
     * 호출자가 지정한 이벤트 이름과 데이터를 수신 대상의 모든 활성 연결에 보낸다.
     * 신규 주문, 주문 수락, 거부, 취소 등 이벤트별 전송 로직을 공통으로 처리한다.
     * 어디로 전송할 건지 , 전송 타입, 전송 데이터
     */
    public void sendNotification(EnumUserRole recipientType, SseEventType eventType, SseNotificationDto data) {
        Long recipientId = switch (recipientType) {
            case OWNER -> data.getStoreId();
            case USER -> data.getUserId();
        };
        CopyOnWriteArrayList<SseEmitter> emitters = getEmitters(recipientType).get(recipientId);
        if (emitters == null) {
            return;
        }

        for (SseEmitter emitter : emitters) {
            try {
                emitter.send(SseEmitter.event()
                        .name(eventType.name())
                        .data(data));
            } catch (IOException | IllegalStateException exception) {
                // 전송에 실패한 emitter만 제거해 같은 대상의 다른 연결은 유지한다.
                removeEmitter(recipientType, recipientId, emitter);
                emitter.completeWithError(exception);
            }
        }
    }

    /**
     * 대상의 모든 활성 연결을 서버에서 종료한다.
     * 마지막 이벤트(조리 완료 등)를 보낸 직후에 호출한다.
     */
    public void disconnect(EnumUserRole recipientType, Long recipientId) {
        CopyOnWriteArrayList<SseEmitter> emitters = getEmitters(recipientType).get(recipientId);
        if (emitters == null) {
            return;
        }

        for (SseEmitter emitter : emitters) {
            // complete()는 onCompletion 콜백을 호출하지만, 콜백 시점에 상관없이 목록에서 먼저 제거해 둔다.
            removeEmitter(recipientType, recipientId, emitter);
            emitter.complete();
        }
    }

    // heartbeat 관련
    // 30초 마다 ping을 보냄
    @Scheduled(fixedRate = HEARTBEAT_INTERVAL)
    public void sendHeartbeats() {
        sendHeartbeats(EnumUserRole.OWNER, emittersByStore);
        sendHeartbeats(EnumUserRole.USER, emittersByUser);
    }

    private void sendHeartbeats(
            EnumUserRole recipientType,
            Map<Long, CopyOnWriteArrayList<SseEmitter>> emittersByRecipient
    ) {
        // heartbeat도 일반 알림과 동일한 공통 전송 메서드를 사용한다.
        emittersByRecipient.forEach((recipientId, emitters) -> {
            for (SseEmitter emitter : emitters) {
                try {
                    emitter.send(SseEmitter.event()
                            .name(SseEventType.HEARTBEAT.name())
                            .data(Map.of("timestamp", Instant.now())));

                } catch (IOException | IllegalStateException exception) {
                    removeEmitter(recipientType, recipientId, emitter);
                    emitter.completeWithError(exception);
                }
            }
        });
    }

    //분기 처리
    // 대상 종류에 따라 매장용 또는 사용자용 연결 목록을 선택한다.
    private Map<Long, CopyOnWriteArrayList<SseEmitter>> getEmitters(EnumUserRole recipientType) {
        return switch (recipientType) {
            case OWNER -> emittersByStore;
            case USER -> emittersByUser;
        };
    }

    // 연결 하나만 제거한다. 목록이 비면 대상 ID에 대한 빈 목록도 맵에서 제거한다.
    private void removeEmitter(EnumUserRole recipientType, Long recipientId, SseEmitter emitter) {
        CopyOnWriteArrayList<SseEmitter> emitters = getEmitters(recipientType).get(recipientId);
        if (emitters != null) {
            emitters.remove(emitter);
            if (emitters.isEmpty()) {
                getEmitters(recipientType).remove(recipientId, emitters);
            }
        }
    }
}

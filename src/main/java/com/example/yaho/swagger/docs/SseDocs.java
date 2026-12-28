package com.example.yaho.swagger.docs;

import com.example.yaho.swagger.annotation.ApiErrors;
import com.example.yaho.swagger.constants.SwaggerTags;

import com.example.yaho.configuration.exception.ErrorCode;
import com.example.yaho.configuration.jwt.JwtUserDetails;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import static org.springframework.http.MediaType.TEXT_EVENT_STREAM_VALUE;

// SSE 알림 API 문서
public interface SseDocs {

    // 사장
    @Operation(tags = SwaggerTags.SSE_OWNER, summary = "가게 알림 연결",
            description = """
                    본인 가게의 주문 알림을 받는 SSE 연결을 엽니다. 프론트에서는 `EventSource`로 연결합니다.

                    | 이벤트 | 시점 |
                    |---|---|
                    | `CONNECTED` | 연결 직후 |
                    | `HEARTBEAT` | 30초마다 |
                    | `NEW_ORDER` | 주문의 결제가 완료됐을 때 |
                    | `ORDER_CANCELLED` | 유저가 결제 완료된 주문을 취소했을 때 |

                    데이터의 `canceledBy`, `cancelReason`은 취소 알림에만 값이 있습니다.

                    연결이 계속 유지되므로 Swagger에서 실행하면 응답 대기 상태로 남습니다.
                    """)
    @ApiResponse(responseCode = "200", description = "연결 성공. 이후 이벤트가 계속 전송됨", content = @Content(
            mediaType = TEXT_EVENT_STREAM_VALUE, schema = @Schema(type = "string"),
            examples = {
                    @ExampleObject(name = "CONNECTED", value = """
                            event:CONNECTED
                            data:{"recipientType":"owner","recipientId":1}
                            """),
                    @ExampleObject(name = "NEW_ORDER", value = """
                            event:NEW_ORDER
                            data:{"storeId":1,"userId":3,"orderId":25,"orderStatus":"주문접수","totalPrice":2860,"firstMenuName":"돈코츠 라멘","menuCount":1,"createdAt":"2026-12-24T12:30:00","canceledBy":null,"cancelReason":null}
                            """)
            }))
    @ApiErrors({ErrorCode.LOGIN_REQUIRED, ErrorCode.ACCESS_DENIED, ErrorCode.STORE_NOT_FOUND})
    SseEmitter connectToStore(@Parameter(description = "본인 가게 ID", example = "1") Long storeId,
                              JwtUserDetails jwtUserDetails);

    // 유저
    @Operation(tags = SwaggerTags.SSE_USER, summary = "내 주문 알림 연결",
            description = """
                    로그인한 유저의 주문 상태 알림을 받는 SSE 연결을 엽니다. 결제에 성공한 뒤 `EventSource`로 연결합니다.

                    | 이벤트 | 시점 |
                    |---|---|
                    | `CONNECTED` | 연결 직후 |
                    | `HEARTBEAT` | 30초마다 |
                    | `ORDER_ACCEPTED` | 사장이 조리중으로 바꿨을 때 |
                    | `ORDER_DELIVERING` | 사장이 배달중으로 바꿨을 때 |
                    | `ORDER_COMPLETED` | 사장이 완료로 바꿨을 때 |
                    | `ORDER_CANCELLED` | 사장이 취소로 바꿨을 때 |

                    연결이 계속 유지되므로 Swagger에서 실행하면 응답 대기 상태로 남습니다.
                    """)
    @ApiResponse(responseCode = "200", description = "연결 성공. 이후 이벤트가 계속 전송됨", content = @Content(
            mediaType = TEXT_EVENT_STREAM_VALUE, schema = @Schema(type = "string"),
            examples = {
                    @ExampleObject(name = "CONNECTED", value = """
                            event:CONNECTED
                            data:{"recipientType":"user","recipientId":3}
                            """),
                    @ExampleObject(name = "ORDER_ACCEPTED", value = """
                            event:ORDER_ACCEPTED
                            data:{"storeId":1,"userId":3,"orderId":25,"orderStatus":"조리중","totalPrice":2860,"firstMenuName":"돈코츠 라멘","menuCount":1,"createdAt":"2026-12-24T12:30:00","canceledBy":null,"cancelReason":null}
                            """)
            }))
    SseEmitter connectToUser(JwtUserDetails jwtUserDetails);
}

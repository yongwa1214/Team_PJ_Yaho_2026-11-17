package com.example.yaho.swagger.docs;

import com.example.yaho.swagger.annotation.ApiErrors;
import com.example.yaho.swagger.constants.SwaggerTags;

import com.example.yaho.application.pay.paypay.model.PayPayGetRes;
import com.example.yaho.application.pay.paypay.model.PayPayPostReq;
import com.example.yaho.application.pay.paypay.model.PayPayPostRes;
import com.example.yaho.configuration.exception.ErrorCode;
import com.example.yaho.configuration.jwt.JwtUserDetails;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.springframework.http.ResponseEntity;

import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

// PayPay 결제 API 문서
public interface PayPayDocs {

    @Operation(tags = SwaggerTags.PAYPAY_USER, summary = "PayPay 결제 코드 생성",
            description = """
                    주문의 PayPay 결제 코드를 만듭니다. 응답의 `url`(웹) 또는 `deeplink`(앱)로 이동해 결제합니다.
                    - 결제 금액은 주문에서 서버가 계산합니다.
                    - 주문접수 상태의 본인 주문만 결제할 수 있습니다.
                    - 결제에 실패하면 같은 주문 ID로 다시 호출할 수 있습니다. 돌려준 포인트는 이때 다시 차감합니다.
                    - 장바구니는 결제에 성공한 것이 확인될 때 비워집니다.
                    - 결제할 금액이 0 이하이면(포인트 전액 사용) 400으로 응답합니다.
                    """,
            requestBody = @RequestBody(required = true, content = @Content(mediaType = APPLICATION_JSON_VALUE,
                    schema = @Schema(implementation = PayPayPostReq.class),
                    examples = @ExampleObject(value = """
                            {
                              "orderId": 25
                            }"""))))
    @ApiResponse(responseCode = "200", description = "생성 성공. expiryDate는 코드 만료 시각(epoch 초)",
            content = @Content(mediaType = APPLICATION_JSON_VALUE,
                    schema = @Schema(implementation = PayPayPostRes.class),
                    examples = @ExampleObject(value = """
                            {
                              "orderId": 25,
                              "merchantPaymentId": "3f2b8c1e-7a4d-4e59-9b36-0c5d8e1f2a47",
                              "url": "https://qr-stg.sandbox.paypay.ne.jp/example",
                              "deeplink": "paypay://payment?link_key=example",
                              "expiryDate": 1798081200
                            }""")))
    @ApiErrors(value = {
            ErrorCode.INVALID_ORDER_REQUEST,
            ErrorCode.LOGIN_REQUIRED,
            ErrorCode.ACCESS_DENIED,
            ErrorCode.ORDER_NOT_FOUND,
            ErrorCode.PAYMENT_NOT_AVAILABLE,
            ErrorCode.PAYMENT_ALREADY_COMPLETED,
            ErrorCode.PAYPAY_REQUEST_FAILED,
            ErrorCode.POINT_NOT_ENOUGH
    }, badRequest = "주문 ID는 필수입니다.")
    ResponseEntity<PayPayPostRes> postPayment(PayPayPostReq req, JwtUserDetails jwtUserDetails);

    @Operation(tags = SwaggerTags.PAYPAY_USER, summary = "결제 상태 조회",
            description = """
                    결제 후 돌아온 화면에서 완료 여부를 확인할 때 호출합니다. 결제대기 건은 PayPay에 상태를 확인해 반영한 뒤 응답합니다.
                    - `paymentStatus`: 결제대기, 결제완료, 결제취소, 결제실패, 환불완료
                    - 처음 결제완료로 바뀔 때 사장에게 새 주문 알림이 전송됩니다. 결제취소·실패로 바뀌고 다른 대기·완료 결제가 없으면 사용 포인트를 돌려줍니다.
                    """)
    @ApiResponse(responseCode = "200", description = "조회 성공", content = @Content(mediaType = APPLICATION_JSON_VALUE,
            schema = @Schema(implementation = PayPayGetRes.class),
            examples = {
                    @ExampleObject(name = "결제완료", value = """
                            {
                              "orderId": 25,
                              "paymentStatus": "결제완료"
                            }"""),
                    @ExampleObject(name = "결제대기", value = """
                            {
                              "orderId": 25,
                              "paymentStatus": "결제대기"
                            }""")
            }))
    @ApiErrors({
            ErrorCode.LOGIN_REQUIRED,
            ErrorCode.ACCESS_DENIED,
            ErrorCode.ORDER_NOT_FOUND,
            ErrorCode.PAYMENT_NOT_FOUND
    })
    ResponseEntity<PayPayGetRes> getPayment(@Parameter(description = "주문 ID", example = "25") Long orderId,
                                            JwtUserDetails jwtUserDetails);
}

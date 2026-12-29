package com.example.yaho.swagger.docs;

import com.example.yaho.swagger.annotation.ApiErrors;
import com.example.yaho.swagger.constants.SwaggerTags;

import com.example.yaho.application.order.model.OrderCancelPatchReq;
import com.example.yaho.application.order.model.OrderDetailGetRes;
import com.example.yaho.application.order.model.OrderGetRes;
import com.example.yaho.application.order.model.OrderPatchReq;
import com.example.yaho.application.order.model.OrderPatchRes;
import com.example.yaho.application.order.model.OrderPostReq;
import com.example.yaho.application.order.model.OrderPostRes;
import com.example.yaho.application.order.model.OrderStoreGetReq;
import com.example.yaho.application.order.model.OrderStoreGetRes;
import com.example.yaho.configuration.exception.ErrorCode;
import com.example.yaho.configuration.jwt.JwtUserDetails;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.springframework.http.ResponseEntity;

import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

// 주문 API 문서
public interface OrderDocs {

    String ORDER_DETAIL_EXAMPLE = """
            {
              "orderId": 25,
              "storeId": 1,
              "storeName": "야호 라멘",
              "storeImage": "store.jpg",
              "storePhone": "03-1234-5678",
              "merchantPaymentId": "3f2b8c1e-9a47-4d2b-8f61-5c0e7a9b1d24",
              "paidAt": "2026-12-24T12:31:10",
              "refund": null,
              "createdAt": "2026-12-24T12:30:00",
              "orderStatus": "주문접수",
              "fulfillmentType": "배달",
              "phone": "010-1234-5678",
              "postcode": "160-0023",
              "address": "도쿄도 신주쿠구 니시신주쿠 2-8-1",
              "addressDetail": "301호",
              "storeRequest": "젓가락은 빼주세요.",
              "riderRequest": "문 앞에 놓아주세요.",
              "pickupTime": null,
              "acceptedAt": null,
              "estimatedAt": null,
              "completedAt": null,
              "canceledAt": null,
              "canceledBy": null,
              "cancelReason": null,
              "menus": [
                {
                  "menuId": 10,
                  "menuName": "돈코츠 라멘",
                  "menuImage": "ramen.jpg",
                  "menuAmount": 2,
                  "basePrice": 980,
                  "lineTotalPrice": 2560,
                  "options": [
                    { "optionGroupName": "토핑 추가", "optionName": "차슈 추가", "optionPrice": 200 },
                    { "optionGroupName": "면 양 선택", "optionName": "면 곱빼기", "optionPrice": 100 }
                  ]
                }
              ],
              "menuTotalPrice": 2560,
              "extraFee": 300,
              "totalPrice": 2860,
              "pointAmount": 500,
              "paymentAmount": 2360
            }""";

    // 유저
    @Operation(tags = SwaggerTags.ORDER_USER, summary = "내 주문 목록 조회",
            description = "로그인한 유저의 주문을 최신순으로 20건씩 조회합니다.")
    @ApiResponse(responseCode = "200", description = "조회 성공", content = @Content(mediaType = APPLICATION_JSON_VALUE,
            schema = @Schema(implementation = OrderGetRes.class),
            examples = @ExampleObject(value = """
                    {
                      "orders": [
                        {
                          "orderId": 25,
                          "storeId": 1,
                          "storeName": "야호 라멘",
                          "storeImage": "store.jpg",
                          "createdAt": "2026-12-24T12:30:00",
                          "orderStatus": "주문접수",
                          "fulfillmentType": "배달",
                          "firstMenuName": "돈코츠 라멘",
                          "menuCount": 1,
                          "totalPrice": 2860,
                          "pointAmount": 500
                        }
                      ],
                      "page": 0,
                      "size": 20,
                      "totalElements": 1,
                      "totalPages": 1,
                      "hasNext": false
                    }""")))
    @ApiErrors({ErrorCode.INVALID_ORDER_REQUEST, ErrorCode.LOGIN_REQUIRED})
    ResponseEntity<OrderGetRes> getOrders(
            @Parameter(description = "페이지 번호 (0부터 시작). 생략하면 첫 페이지", example = "0") Integer page,
            @Parameter(description = "조회할 월(yyyy-MM). 생략하면 전체 기간", example = "2026-12") String month,
            JwtUserDetails jwtUserDetails);

    @Operation(tags = SwaggerTags.ORDER_USER, summary = "내 주문 상세 조회",
            description = """
                    본인 주문 하나를 메뉴, 옵션과 함께 조회합니다. 다른 사용자의 주문이면 404로 응답합니다.
                    - `totalPrice` = `menuTotalPrice`(메뉴 합계) + `extraFee`(배달은 배달비, 직접수령은 포장비 200)
                    - `paymentAmount`(실제 결제 금액) = `totalPrice` - `pointAmount`
                    - `merchantPaymentId`(주문번호)와 `paidAt`(결제일시)는 결제 전이면 null입니다.
                    """)
    @ApiResponse(responseCode = "200", description = "조회 성공", content = @Content(mediaType = APPLICATION_JSON_VALUE,
            schema = @Schema(implementation = OrderDetailGetRes.class),
            examples = @ExampleObject(value = ORDER_DETAIL_EXAMPLE)))
    @ApiErrors({ErrorCode.LOGIN_REQUIRED, ErrorCode.ORDER_NOT_FOUND})
    ResponseEntity<OrderDetailGetRes> getOrderDetail(@Parameter(description = "주문 ID", example = "25") Long orderId,
                                                     JwtUserDetails jwtUserDetails);

    @Operation(tags = SwaggerTags.ORDER_USER, summary = "주문 생성",
            description = """
                    내 장바구니에 담긴 메뉴로 주문을 만듭니다. 메뉴와 금액은 서버가 장바구니에서 계산하므로 보내지 않습니다.
                    - `fulfillmentType`: 직접수령 또는 배달
                    - 배달이면 `postcode`와 `address`가 필수입니다.
                    - `pointAmount`를 생략하면 포인트를 사용하지 않습니다.
                    - 주문 후 응답의 `orderId`로 PayPay 결제 코드 생성 API를 호출합니다.
                    - 사용한 포인트는 주문 생성 때 차감하며, 취소하거나 결제에 실패하면 돌려줍니다. 100P 단위로 메뉴 금액까지만 사용할 수 있습니다.
                    - `riderRequest`는 배달, `pickupTime`은 직접수령 주문에만 저장합니다.
                    - 이 시점에는 장바구니가 바뀌지 않습니다.
                    """,
            requestBody = @RequestBody(required = true, content = @Content(mediaType = APPLICATION_JSON_VALUE,
                    schema = @Schema(implementation = OrderPostReq.class),
                    examples = {
                            @ExampleObject(name = "배달", value = """
                                    {
                                      "fulfillmentType": "배달",
                                      "phone": "010-1234-5678",
                                      "postcode": "160-0023",
                                      "address": "도쿄도 신주쿠구 니시신주쿠 2-8-1",
                                      "addressDetail": "301호",
                                      "storeRequest": "젓가락은 빼주세요.",
                                      "riderRequest": "문 앞에 놓아주세요.",
                                      "pointAmount": 500
                                    }"""),
                            @ExampleObject(name = "직접수령", value = """
                                    {
                                      "fulfillmentType": "직접수령",
                                      "phone": "010-1234-5678"
                                    }""")
                    })))
    @ApiResponse(responseCode = "200", description = "주문 생성 성공", content = @Content(mediaType = APPLICATION_JSON_VALUE,
            schema = @Schema(implementation = OrderPostRes.class),
            examples = @ExampleObject(value = """
                    {
                      "orderId": 25,
                      "totalPrice": 2860,
                      "pointAmount": 500,
                      "paymentAmount": 2360
                    }""")))
    @ApiErrors(value = {
            ErrorCode.CART_EMPTY,
            ErrorCode.STORE_CLOSED,
            ErrorCode.INVALID_ORDER_REQUEST,
            ErrorCode.ORDER_MENU_UNAVAILABLE,
            ErrorCode.MIN_ORDER_PRICE_NOT_MET,
            ErrorCode.POINT_NOT_ENOUGH,
            ErrorCode.POINT_EXCEEDS_MENU_PRICE,
            ErrorCode.POINT_INVALID_UNIT,
            ErrorCode.PICKUP_NOT_AVAILABLE,
            ErrorCode.LOGIN_REQUIRED,
            ErrorCode.ACCESS_DENIED,
            ErrorCode.USER_NOT_FOUND
    }, badRequest = {"수령 방식은 필수입니다.", "사용 포인트는 0 이상이어야 합니다."})
    ResponseEntity<OrderPostRes> postOrder(OrderPostReq req, JwtUserDetails jwtUserDetails);

    @Operation(tags = SwaggerTags.ORDER_USER, summary = "주문 취소",
            description = "본인 주문을 취소합니다. 주문접수 상태에서만 가능하며, 조리가 시작되면 취소할 수 없습니다. 결제가 완료된 주문이면 사장에게 알림이 전송됩니다. 본문은 생략할 수 있습니다.",
            requestBody = @RequestBody(required = false, content = @Content(mediaType = APPLICATION_JSON_VALUE,
                    schema = @Schema(implementation = OrderCancelPatchReq.class),
                    examples = @ExampleObject(value = """
                            {
                              "cancelReason": "주문 실수"
                            }"""))))
    @ApiResponse(responseCode = "200", description = "취소 성공", content = @Content(mediaType = APPLICATION_JSON_VALUE,
            schema = @Schema(implementation = OrderPatchRes.class),
            examples = @ExampleObject(value = """
                    {
                      "orderId": 25,
                      "orderStatus": "취소"
                    }""")))
    @ApiErrors({ErrorCode.LOGIN_REQUIRED, ErrorCode.ORDER_NOT_FOUND, ErrorCode.INVALID_ORDER_STATUS_CHANGE,
            ErrorCode.PAYPAY_REFUND_FAILED})
    ResponseEntity<OrderPatchRes> cancelOrder(@Parameter(description = "주문 ID", example = "25") Long orderId,
                                              OrderCancelPatchReq req,
                                              JwtUserDetails jwtUserDetails);

    // 사장
    @Operation(tags = SwaggerTags.ORDER_OWNER, summary = "내 가게 주문 목록 조회",
            description = "본인 가게의 결제 완료된 주문을 최신순으로 20건씩 조회합니다. 가게는 로그인 정보로 찾습니다.",
            parameters = {
                    @Parameter(name = "page", in = ParameterIn.QUERY, description = "페이지 번호 (0부터 시작). 생략하면 첫 페이지",
                            schema = @Schema(type = "integer"), example = "0"),
                    @Parameter(name = "orderStatus", in = ParameterIn.QUERY,
                            description = "주문 상태. 여러 개를 보낼 수 있으며(쉼표 구분) 생략하면 전체 조회",
                            schema = @Schema(type = "string"), example = "주문접수,조리중"),
                    @Parameter(name = "startDate", in = ParameterIn.QUERY, description = "시작일(yyyy-MM-dd, 포함)",
                            schema = @Schema(type = "string", format = "date"), example = "2026-12-01"),
                    @Parameter(name = "endDate", in = ParameterIn.QUERY, description = "종료일(yyyy-MM-dd, 포함)",
                            schema = @Schema(type = "string", format = "date"), example = "2026-12-31")
            })
    @ApiResponse(responseCode = "200", description = "조회 성공", content = @Content(mediaType = APPLICATION_JSON_VALUE,
            schema = @Schema(implementation = OrderStoreGetRes.class),
            examples = @ExampleObject(value = """
                    {
                      "orders": [
                        {
                          "orderId": 25,
                          "merchantPaymentId": "3f2b8c1e-9a47-4d2b-8f61-5c0e7a9b1d24",
                          "canceledBy": null,
                          "cancelReason": null,
                          "createdAt": "2026-12-24T12:30:00",
                          "orderStatus": "주문접수",
                          "fulfillmentType": "배달",
                          "phone": "010-1234-5678",
                          "postcode": "160-0023",
                          "address": "도쿄도 신주쿠구 니시신주쿠 2-8-1",
                          "addressDetail": "301호",
                          "firstMenuName": "돈코츠 라멘",
                          "menuCount": 1,
                          "totalPrice": 2860,
                          "paymentAmount": 2360
                        }
                      ],
                      "page": 0,
                      "size": 20,
                      "totalElements": 1,
                      "totalPages": 1,
                      "hasNext": false
                    }""")))
    @ApiErrors({ErrorCode.INVALID_ORDER_REQUEST, ErrorCode.LOGIN_REQUIRED, ErrorCode.STORE_NOT_FOUND})
    ResponseEntity<OrderStoreGetRes> getStoreOrders(@Parameter(hidden = true) OrderStoreGetReq req,
                                                    JwtUserDetails jwtUserDetails);

    @Operation(tags = SwaggerTags.ORDER_OWNER, summary = "내 가게 주문 상세 조회",
            description = "본인 가게에 들어온 주문 하나를 메뉴, 옵션과 함께 조회합니다. 다른 가게의 주문이면 404로 응답합니다.")
    @ApiResponse(responseCode = "200", description = "조회 성공", content = @Content(mediaType = APPLICATION_JSON_VALUE,
            schema = @Schema(implementation = OrderDetailGetRes.class),
            examples = @ExampleObject(value = ORDER_DETAIL_EXAMPLE)))
    @ApiErrors({ErrorCode.LOGIN_REQUIRED, ErrorCode.ORDER_NOT_FOUND})
    ResponseEntity<OrderDetailGetRes> getStoreOrderDetail(@Parameter(description = "주문 ID", example = "25") Long orderId,
                                                          JwtUserDetails jwtUserDetails);

    @Operation(tags = SwaggerTags.ORDER_OWNER, summary = "주문 상태 변경",
            description = """
                    본인 가게 주문의 상태를 바꿉니다. 바뀐 상태는 유저에게 알림으로 전송됩니다.
                    - 주문접수 → 조리중 → 완료 순서로만 바꿀 수 있습니다. 배달 주문은 조리중 → 배달중 → 완료로도 바꿀 수 있습니다.
                    - 취소(주문 거절)는 주문접수 상태에서만 가능합니다.
                    """,
            requestBody = @RequestBody(required = true, content = @Content(mediaType = APPLICATION_JSON_VALUE,
                    schema = @Schema(implementation = OrderPatchReq.class),
                    examples = {
                            @ExampleObject(name = "조리 시작", value = """
                                    {
                                      "orderStatus": "조리중",
                                      "estimatedMinutes": 30
                                    }"""),
                            @ExampleObject(name = "완료", value = """
                                    {
                                      "orderStatus": "완료"
                                    }"""),
                            @ExampleObject(name = "주문 거절", value = """
                                    {
                                      "orderStatus": "취소",
                                      "cancelReason": "재료 소진"
                                    }""")
                    })))
    @ApiResponse(responseCode = "200", description = "변경 성공", content = @Content(mediaType = APPLICATION_JSON_VALUE,
            schema = @Schema(implementation = OrderPatchRes.class),
            examples = @ExampleObject(value = """
                    {
                      "orderId": 25,
                      "orderStatus": "조리중"
                    }""")))
    @ApiErrors(value = {
            ErrorCode.LOGIN_REQUIRED,
            ErrorCode.ORDER_NOT_FOUND,
            ErrorCode.INVALID_ORDER_STATUS_CHANGE,
            ErrorCode.PAYPAY_REFUND_FAILED
    }, badRequest = "주문 상태는 필수입니다.")
    ResponseEntity<OrderPatchRes> patchOrderStatus(@Parameter(description = "주문 ID", example = "25") Long orderId,
                                                   OrderPatchReq req,
                                                   JwtUserDetails jwtUserDetails);
}

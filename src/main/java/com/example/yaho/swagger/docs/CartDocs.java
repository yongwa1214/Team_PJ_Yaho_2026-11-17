package com.example.yaho.swagger.docs;

import com.example.yaho.swagger.annotation.ApiErrors;
import com.example.yaho.swagger.constants.SwaggerTags;

import com.example.yaho.application.cart.model.CartGetRes;
import com.example.yaho.application.cart.model.CartPostReq;
import com.example.yaho.application.cart.model.CartPutReq;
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
import org.springframework.http.ResponseEntity;

import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

// 장바구니 API 문서
public interface CartDocs {

    @Operation(tags = SwaggerTags.CART_USER, summary = "장바구니 담기",
            description = """
                    메뉴와 선택한 옵션을 장바구니에 담습니다. 로그인이 필요합니다.
                    - 판매중인 메뉴만 담을 수 있습니다.
                    - 한 번에 한 가게의 메뉴만 담을 수 있습니다. 다른 가게의 메뉴가 담겨 있으면 먼저 비워야 합니다.
                    - 사장 계정으로 호출하면 담지 않고 200만 응답합니다.
                    """,
            requestBody = @RequestBody(required = true, content = @Content(mediaType = APPLICATION_JSON_VALUE,
                    schema = @Schema(implementation = CartPostReq.class),
                    examples = {
                            @ExampleObject(name = "옵션 포함", value = """
                                    {
                                      "storeId": 1,
                                      "menuId": 10,
                                      "quantity": 2,
                                      "options": [101, 103]
                                    }"""),
                            @ExampleObject(name = "옵션 없음", value = """
                                    {
                                      "storeId": 1,
                                      "menuId": 10,
                                      "quantity": 1
                                    }""")
                    })))
    @ApiResponse(responseCode = "200", description = "담기 성공 (응답 본문 없음)", content = @Content)
    @ApiErrors(value = {ErrorCode.INVALID_MENU_OPTION, ErrorCode.LOGIN_REQUIRED}, badRequest = {
            "최소 수량은 1입니다.",
            "메뉴를 찾을 수 없습니다.",
            "판매중인 메뉴만 장바구니에 담을 수 있습니다.",
            "메뉴와 매장 정보가 일치하지 않습니다.",
            "사용자를 찾을 수 없습니다.",
            "다른 매장의 장바구니가 이미 존재합니다."
    })
    ResponseEntity<?> saveCart(CartPostReq cartPostReq, JwtUserDetails jwtUserDetails);

    @Operation(tags = SwaggerTags.CART_USER, summary = "내 장바구니 조회",
            description = "로그인한 유저의 장바구니를 옵션과 함께 조회합니다. 비어 있으면 빈 배열입니다. `price`는 옵션을 뺀 메뉴 단가입니다. 항목마다 가게 정보가 들어가며, `packingFee`는 직접수령 때의 포장비입니다.")
    @ApiResponse(responseCode = "200", description = "조회 성공", content = @Content(mediaType = APPLICATION_JSON_VALUE,
            array = @ArraySchema(schema = @Schema(implementation = CartGetRes.class)),
            examples = @ExampleObject(value = """
                    [
                      {
                        "cartId": 5,
                        "storeId": 1,
                        "storeName": "야호 라멘",
                        "deliveryFee": 300,
                        "minOrderPrice": 1000,
                        "packingFee": 200,
                        "menuId": 10,
                        "menuName": "돈코츠 라멘",
                        "menuImage": "ramen.jpg",
                        "price": 980,
                        "quantity": 2,
                        "status": "판매중",
                        "options": [
                          { "optionId": 101, "optionGroupName": "토핑 추가", "optionName": "차슈 추가", "optionPrice": 200 },
                          { "optionId": 103, "optionGroupName": "면 양 선택", "optionName": "면 곱빼기", "optionPrice": 100 }
                        ]
                      }
                    ]""")))
    @ApiErrors(ErrorCode.LOGIN_REQUIRED)
    ResponseEntity<?> findCart(JwtUserDetails jwtUserDetails);

    @Operation(tags = SwaggerTags.CART_USER, summary = "장바구니 수량·옵션 변경",
            description = "내 장바구니 항목 하나의 수량과 옵션을 바꿉니다. 수량은 필수이며 1 이상이어야 합니다. `options`는 최종으로 남길 옵션 전체이며, 생략하면 유지하고 `[]`이면 모두 제거합니다.",
            requestBody = @RequestBody(required = true, content = @Content(mediaType = APPLICATION_JSON_VALUE,
                    schema = @Schema(implementation = CartPutReq.class),
                    examples = @ExampleObject(value = """
                            {
                              "cartId": 5,
                              "quantity": 3,
                              "options": [101, 103]
                            }"""))))
    @ApiResponse(responseCode = "200", description = "변경 성공 (응답 본문 없음)", content = @Content)
    @ApiErrors(value = {ErrorCode.LOGIN_REQUIRED, ErrorCode.CART_ITEM_NOT_FOUND, ErrorCode.INVALID_MENU_OPTION},
            badRequest = "수량은 1 이상이어야 합니다.")
    ResponseEntity<?> updateCart(CartPutReq cartPutReq, JwtUserDetails jwtUserDetails);

    @Operation(tags = SwaggerTags.CART_USER, summary = "장바구니 전체 비우기",
            description = "내 장바구니의 모든 항목을 삭제합니다.")
    @ApiResponse(responseCode = "200", description = "삭제 성공 (응답 본문 없음)", content = @Content)
    @ApiErrors(ErrorCode.LOGIN_REQUIRED)
    ResponseEntity<?> deleteCart(JwtUserDetails jwtUserDetails);

    @Operation(tags = SwaggerTags.CART_USER, summary = "장바구니 항목 삭제",
            description = "내 장바구니 항목 하나를 옵션과 함께 삭제합니다.")
    @ApiResponse(responseCode = "200", description = "삭제 성공 (응답 본문 없음)", content = @Content)
    @ApiErrors(value = ErrorCode.LOGIN_REQUIRED, badRequest = "장바구니 항목을 찾을 수 없습니다.")
    ResponseEntity<?> deleteCart(@Parameter(description = "장바구니 항목 ID", example = "5") Long cartId,
                                 JwtUserDetails jwtUserDetails);
}

package com.example.yaho.swagger.docs;

import com.example.yaho.swagger.annotation.ApiErrors;
import com.example.yaho.swagger.form.MultipartForms;
import com.example.yaho.swagger.constants.SwaggerTags;

import com.example.yaho.application.menu.model.category.MenuCategoryOrderPatchReq;
import com.example.yaho.application.menu.model.category.MenuCategoryPatchReq;
import com.example.yaho.application.menu.model.category.MenuCategoryPostReq;
import com.example.yaho.application.menu.model.menu.MenuGetRes;
import com.example.yaho.application.menu.model.menu.MenuPostReq;
import com.example.yaho.application.menu.model.menu.MenuPutReq;
import com.example.yaho.application.menu.model.menu.MenuRecommendationGetRes;
import com.example.yaho.application.menu.model.menu.MenuStatusPatchReq;
import com.example.yaho.application.menu.model.option.MenuOptionBatchPostReq;
import com.example.yaho.application.menu.model.option.MenuOptionGetRes;
import com.example.yaho.application.menu.model.option.MenuOptionPutReq;
import com.example.yaho.configuration.exception.ErrorCode;
import com.example.yaho.configuration.jwt.JwtUserDetails;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Encoding;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;
import static org.springframework.http.MediaType.MULTIPART_FORM_DATA_VALUE;

// 메뉴 API 문서
// 주의: MenuController에 @Validated가 있어서 파라미터의 @Valid, @NotEmpty를 컨트롤러와 똑같이 적어야 한다.
//      다르면 요청할 때 ConstraintDeclarationException이 발생한다.
public interface MenuDocs {

    // 유저
    @Operation(tags = SwaggerTags.MENU_USER, summary = "가게 메뉴 목록 조회",
            description = """
                    가게 메뉴를 카테고리별로 묶어 조회합니다. 로그인 없이 호출할 수 있습니다.
                    - 판매중과 품절 메뉴만 보입니다.
                    - `uncategorizedMenus`는 카테고리가 없는 메뉴입니다.
                    """)
    @SecurityRequirements
    @ApiResponse(responseCode = "200", description = "조회 성공", content = @Content(mediaType = APPLICATION_JSON_VALUE,
            schema = @Schema(implementation = MenuGetRes.class),
            examples = @ExampleObject(value = """
                    {
                      "storeId": 1,
                      "categories": [
                        {
                          "mcId": 1,
                          "categoryName": "라멘",
                          "sortOrder": 0,
                          "mcTag": "메인",
                          "menus": [
                            {
                              "menuId": 10,
                              "menuName": "돈코츠 라멘",
                              "menuDescription": "12시간 우려낸 진한 돼지 뼈 육수",
                              "price": 980,
                              "menuImage": "/pic/menu/10/ramen.jpg",
                              "status": "판매중"
                            }
                          ]
                        }
                      ],
                      "uncategorizedMenus": []
                    }""")))
    @ApiErrors(ErrorCode.STORE_NOT_FOUND)
    ResponseEntity<MenuGetRes> getUserStoreMenus(@Parameter(description = "가게 ID", example = "1") Long storeId);

    @Operation(tags = SwaggerTags.MENU_USER, summary = "메뉴 상세와 옵션 조회",
            description = "메뉴 정보와 옵션을 함께 조회합니다. 옵션은 부모 옵션(묶음)과 그 아래 선택지(`children`)로 구성됩니다. 판매중과 품절 메뉴만 조회되며 로그인 없이 호출할 수 있습니다.")
    @SecurityRequirements
    @ApiResponse(responseCode = "200", description = "조회 성공", content = @Content(mediaType = APPLICATION_JSON_VALUE,
            schema = @Schema(implementation = MenuOptionGetRes.class),
            examples = @ExampleObject(value = """
                    {
                      "menuId": 10,
                      "menuName": "돈코츠 라멘",
                      "menuDescription": "12시간 우려낸 진한 돼지 뼈 육수",
                      "price": 980,
                      "menuImage": "/pic/menu/10/ramen.jpg",
                      "status": "판매중",
                      "options": [
                        {
                          "moId": 100,
                          "optionName": "토핑 추가",
                          "optionPrice": 0,
                          "isRequired": false,
                          "children": [
                            {
                              "moId": 101,
                              "optionName": "차슈 추가",
                              "optionPrice": 200,
                              "isRequired": false
                            }
                          ]
                        }
                      ]
                    }""")))
    @ApiErrors(ErrorCode.MENU_NOT_FOUND)
    ResponseEntity<MenuOptionGetRes> getUserMenuOptions(@Parameter(description = "메뉴 ID", example = "10") Long menuId);

    // 사장 - 조회
    @Operation(tags = SwaggerTags.MENU_OWNER, summary = "내 가게 메뉴 목록 조회",
            description = "본인 가게의 메뉴를 카테고리별로 조회합니다. 유저용 조회와 달리 숨김 메뉴도 포함됩니다.")
    @ApiResponse(responseCode = "200", description = "조회 성공", content = @Content(mediaType = APPLICATION_JSON_VALUE,
            schema = @Schema(implementation = MenuGetRes.class),
            examples = @ExampleObject(value = """
                    {
                      "storeId": 1,
                      "categories": [
                        {
                          "mcId": 1,
                          "categoryName": "라멘",
                          "sortOrder": 0,
                          "mcTag": "메인",
                          "menus": [
                            {
                              "menuId": 10,
                              "menuName": "돈코츠 라멘",
                              "menuDescription": "12시간 우려낸 진한 돼지 뼈 육수",
                              "price": 980,
                              "menuImage": "/pic/menu/10/ramen.jpg",
                              "status": "판매중"
                            }
                          ]
                        }
                      ],
                      "uncategorizedMenus": [
                        {
                          "menuId": 15,
                          "menuName": "여름 한정 냉라멘",
                          "menuDescription": "시원한 간장 육수",
                          "price": 1100,
                          "status": "숨김"
                        }
                      ]
                    }""")))
    @ApiErrors(ErrorCode.ACCESS_DENIED)
    ResponseEntity<MenuGetRes> getOwnerStoreMenus(@Parameter(description = "본인 가게 ID", example = "1") Long storeId,
                                                  JwtUserDetails jwtUserDetails);

    @Operation(tags = SwaggerTags.MENU_OWNER, summary = "내 메뉴 상세와 옵션 조회",
            description = "본인 가게 메뉴 하나를 옵션과 함께 조회합니다. 숨김 메뉴도 조회할 수 있습니다.")
    @ApiResponse(responseCode = "200", description = "조회 성공", content = @Content(mediaType = APPLICATION_JSON_VALUE,
            schema = @Schema(implementation = MenuOptionGetRes.class),
            examples = @ExampleObject(value = """
                    {
                      "menuId": 15,
                      "menuName": "여름 한정 냉라멘",
                      "menuDescription": "시원한 간장 육수",
                      "price": 1100,
                      "status": "숨김",
                      "options": [
                        {
                          "moId": 110,
                          "optionName": "면 양 선택",
                          "optionPrice": 0,
                          "isRequired": true,
                          "children": [
                            {
                              "moId": 111,
                              "optionName": "곱빼기",
                              "optionPrice": 100,
                              "isRequired": false
                            }
                          ]
                        }
                      ]
                    }""")))
    @ApiErrors({ErrorCode.ACCESS_DENIED, ErrorCode.MENU_NOT_FOUND})
    ResponseEntity<MenuOptionGetRes> getOwnerMenuOptions(@Parameter(description = "메뉴 ID", example = "15") Long menuId,
                                                         JwtUserDetails jwtUserDetails);

    // 사장 - 등록
    @Operation(tags = SwaggerTags.MENU_OWNER, summary = "메뉴 카테고리 등록",
            description = "본인 가게에 메뉴 카테고리를 추가합니다. `sortOrder`를 생략하면 마지막 순서로 들어갑니다. `mcTag`는 메인, 사이드, 음료 중 하나이며 생략하면 분류가 없습니다.",
            requestBody = @RequestBody(required = true, content = @Content(mediaType = APPLICATION_JSON_VALUE,
                    schema = @Schema(implementation = MenuCategoryPostReq.class),
                    examples = @ExampleObject(value = """
                            {
                              "categoryName": "라멘",
                              "sortOrder": 0,
                              "mcTag": "메인"
                            }"""))))
    @ApiResponse(responseCode = "201", description = "등록 성공 (응답 본문 없음)", content = @Content)
    @ApiErrors({ErrorCode.INVALID_MENU_CATEGORY, ErrorCode.ACCESS_DENIED, ErrorCode.STORE_NOT_FOUND})
    ResponseEntity<?> createMenuCategory(@Valid MenuCategoryPostReq request, JwtUserDetails jwtUserDetails);

    @Operation(tags = SwaggerTags.MENU_OWNER, summary = "메뉴 등록",
            description = """
                    메뉴와 옵션을 함께 등록합니다. `multipart/form-data`로 이미지(`img`)와 JSON(`request`)을 보냅니다.
                    - `img`와 `options`는 생략할 수 있습니다.
                    - `status`는 판매중, 품절, 숨김 중 하나이며 생략하면 판매중입니다.
                    - 부모 옵션의 가격은 항상 0이고, 가격은 `children`에 적습니다.
                    """,
            requestBody = @RequestBody(required = true, content = @Content(mediaType = MULTIPART_FORM_DATA_VALUE,
                    schema = @Schema(implementation = MultipartForms.MenuCreate.class),
                    encoding = @Encoding(name = "request", contentType = APPLICATION_JSON_VALUE))))
    @ApiResponse(responseCode = "201", description = "등록 성공 (응답 본문 없음)", content = @Content)
    @ApiErrors({
            ErrorCode.INVALID_MENU_UPDATE,
            ErrorCode.ACCESS_DENIED,
            ErrorCode.STORE_NOT_FOUND,
            ErrorCode.MENU_CATEGORY_NOT_FOUND
    })
    ResponseEntity<?> createMenu(MultipartFile img, @Valid MenuPostReq request, JwtUserDetails jwtUserDetails);

    @Operation(tags = SwaggerTags.MENU_OWNER, summary = "메뉴 옵션 추가",
            description = """
                    이미 등록된 메뉴에 옵션을 추가합니다. 여러 개를 한 번에 보낼 수 있습니다.
                    - `parentId`가 없으면 새 부모 옵션을 만들고 `children`을 함께 등록합니다. 부모의 `optionPrice`는 필수지만 0으로 저장됩니다.
                    - `parentId`가 있으면 그 부모 옵션 아래에 선택지로 추가합니다. 이때 `children`은 보낼 수 없습니다.
                    """,
            requestBody = @RequestBody(required = true, content = @Content(mediaType = APPLICATION_JSON_VALUE,
                    schema = @Schema(implementation = MenuOptionBatchPostReq.class),
                    examples = {
                            @ExampleObject(name = "부모 옵션과 선택지 등록", value = """
                                    {
                                      "menuId": 10,
                                      "options": [
                                        {
                                          "optionName": "맵기 선택",
                                          "optionPrice": 0,
                                          "isRequired": true,
                                          "children": [
                                            { "optionName": "보통맛", "optionPrice": 0 },
                                            { "optionName": "매운맛", "optionPrice": 50 }
                                          ]
                                        }
                                      ]
                                    }"""),
                            @ExampleObject(name = "기존 부모 옵션에 선택지 추가", value = """
                                    {
                                      "menuId": 10,
                                      "options": [
                                        {
                                          "parentId": 100,
                                          "optionName": "김 추가",
                                          "optionPrice": 80,
                                          "isRequired": false
                                        }
                                      ]
                                    }""")
                    })))
    @ApiResponse(responseCode = "201", description = "추가 성공 (응답 본문 없음)", content = @Content)
    @ApiErrors({ErrorCode.INVALID_MENU_OPTION, ErrorCode.ACCESS_DENIED, ErrorCode.MENU_NOT_FOUND})
    ResponseEntity<?> createMenuOptions(@Valid MenuOptionBatchPostReq request, JwtUserDetails jwtUserDetails);

    @Operation(tags = SwaggerTags.MENU_USER, summary = "장바구니 추천 메뉴 조회",
            description = "가게의 판매중인 사이드, 음료 메뉴를 조회합니다. 카테고리에 분류가 지정된 메뉴만 나오며 로그인 없이 호출할 수 있습니다.")
    @SecurityRequirements
    @ApiResponse(responseCode = "200", description = "조회 성공", content = @Content(mediaType = APPLICATION_JSON_VALUE,
            schema = @Schema(implementation = MenuRecommendationGetRes.class),
            examples = @ExampleObject(value = """
                    {
                      "storeId": 1,
                      "sides": [
                        {
                          "menuId": 20,
                          "menuName": "교자",
                          "menuDescription": "바삭한 군만두 5개",
                          "price": 400,
                          "status": "판매중",
                          "hotMenu": false
                        }
                      ],
                      "drinks": [
                        {
                          "menuId": 30,
                          "menuName": "콜라",
                          "menuDescription": "500ml",
                          "price": 200,
                          "status": "판매중",
                          "hotMenu": false
                        }
                      ]
                    }""")))
    @ApiErrors(ErrorCode.STORE_NOT_FOUND)
    ResponseEntity<MenuRecommendationGetRes> getStoreRecommendationMenus(
            @Parameter(description = "가게 ID", example = "1") Long storeId);

    @Operation(tags = SwaggerTags.MENU_OWNER, summary = "메뉴 복사",
            description = "본인 가게 메뉴를 옵션, 이미지와 함께 복사합니다. 복사본은 이름 뒤에 `(복사)`가 붙고 숨김 상태이며 인기 메뉴가 아닙니다.")
    @ApiResponse(responseCode = "201", description = "복사 성공 (응답 본문 없음)", content = @Content)
    @ApiErrors({ErrorCode.ACCESS_DENIED, ErrorCode.MENU_NOT_FOUND})
    ResponseEntity<?> copyMenu(@Parameter(description = "원본 메뉴 ID", example = "10") Long menuId,
                               JwtUserDetails jwtUserDetails);

    // 사장 - 수정
    @Operation(tags = SwaggerTags.MENU_OWNER, summary = "메뉴 수정",
            description = """
                    메뉴 정보를 수정합니다. `multipart/form-data`로 이미지(`img`)와 JSON(`request`)을 보냅니다.
                    - `img`를 보내지 않으면 기존 이미지를 유지합니다.
                    - `status`를 생략하면 판매중으로 바뀝니다.
                    - 숨김으로 바꾸면 유저 장바구니에 담긴 이 메뉴가 삭제됩니다.
                    - 옵션은 이 API로 수정할 수 없습니다.
                    """,
            requestBody = @RequestBody(required = true, content = @Content(mediaType = MULTIPART_FORM_DATA_VALUE,
                    schema = @Schema(implementation = MultipartForms.MenuUpdate.class),
                    encoding = @Encoding(name = "request", contentType = APPLICATION_JSON_VALUE))))
    @ApiResponse(responseCode = "200", description = "수정 성공 (응답 본문 없음)", content = @Content)
    @ApiErrors({
            ErrorCode.INVALID_MENU_UPDATE,
            ErrorCode.ACCESS_DENIED,
            ErrorCode.MENU_NOT_FOUND,
            ErrorCode.STORE_NOT_FOUND,
            ErrorCode.MENU_CATEGORY_NOT_FOUND
    })
    ResponseEntity<?> updateMenu(MultipartFile img, @Valid MenuPutReq request, JwtUserDetails jwtUserDetails);

    @Operation(tags = SwaggerTags.MENU_OWNER, summary = "메뉴 카테고리 수정",
            description = "본인 가게 카테고리의 이름과 분류를 바꿉니다. `mcTag`를 생략하면 기존 분류를 유지합니다.",
            requestBody = @RequestBody(required = true, content = @Content(mediaType = APPLICATION_JSON_VALUE,
                    schema = @Schema(implementation = MenuCategoryPatchReq.class),
                    examples = @ExampleObject(value = """
                            {
                              "mcId": 1,
                              "categoryName": "대표 라멘",
                              "mcTag": "메인"
                            }"""))))
    @ApiResponse(responseCode = "200", description = "수정 성공 (응답 본문 없음)", content = @Content)
    @ApiErrors({ErrorCode.ACCESS_DENIED, ErrorCode.STORE_NOT_FOUND, ErrorCode.MENU_CATEGORY_NOT_FOUND})
    ResponseEntity<?> updateMenuCategory(@Valid MenuCategoryPatchReq request, JwtUserDetails jwtUserDetails);

    @Operation(tags = SwaggerTags.MENU_OWNER, summary = "메뉴 옵션 수정",
            description = """
                    옵션 하나의 이름, 가격, 필수 여부를 수정합니다.
                    - 부모 옵션: `isRequired`가 필수이고, 가격은 보낸 값과 상관없이 0으로 저장됩니다.
                    - 선택지(자식 옵션): `isRequired`는 무시되고 항상 false입니다.
                    """,
            requestBody = @RequestBody(required = true, content = @Content(mediaType = APPLICATION_JSON_VALUE,
                    schema = @Schema(implementation = MenuOptionPutReq.class),
                    examples = {
                            @ExampleObject(name = "선택지 수정", value = """
                                    {
                                      "optionName": "차슈 2장 추가",
                                      "optionPrice": 350
                                    }"""),
                            @ExampleObject(name = "부모 옵션 수정", value = """
                                    {
                                      "optionName": "토핑 선택",
                                      "optionPrice": 0,
                                      "isRequired": true
                                    }""")
                    })))
    @ApiResponse(responseCode = "200", description = "수정 성공 (응답 본문 없음)", content = @Content)
    @ApiErrors({ErrorCode.INVALID_MENU_OPTION, ErrorCode.ACCESS_DENIED, ErrorCode.MENU_NOT_FOUND})
    ResponseEntity<?> updateMenuOption(@Parameter(description = "옵션 ID", example = "101") Long moId,
                                       @Valid MenuOptionPutReq request,
                                       JwtUserDetails jwtUserDetails);

    @Operation(tags = SwaggerTags.MENU_OWNER, summary = "메뉴 카테고리 순서 변경",
            description = "본인 가게의 카테고리 순서를 한 번에 바꿉니다. 가게의 모든 카테고리를 빠짐없이 보내야 하며, `mcId`와 `sortOrder`는 중복될 수 없습니다.",
            requestBody = @RequestBody(required = true, content = @Content(mediaType = APPLICATION_JSON_VALUE,
                    array = @ArraySchema(schema = @Schema(implementation = MenuCategoryOrderPatchReq.class)),
                    examples = @ExampleObject(value = """
                            [
                              { "mcId": 2, "sortOrder": 0 },
                              { "mcId": 1, "sortOrder": 1 }
                            ]"""))))
    @ApiResponse(responseCode = "200", description = "변경 성공 (응답 본문 없음)", content = @Content)
    @ApiErrors({ErrorCode.INVALID_MENU_CATEGORY, ErrorCode.ACCESS_DENIED, ErrorCode.STORE_NOT_FOUND})
    ResponseEntity<?> updateMenuCategoryOrder(@NotEmpty List<@Valid MenuCategoryOrderPatchReq> request,
                                              JwtUserDetails jwtUserDetails);

    @Operation(tags = SwaggerTags.MENU_OWNER, summary = "메뉴 판매 상태 변경",
            description = "메뉴 상태를 판매중, 품절, 숨김 중 하나로 바꿉니다. 숨김으로 바꾸면 유저 장바구니에 담긴 이 메뉴가 삭제됩니다. 삭제는 메뉴 삭제 API를 사용하세요.",
            requestBody = @RequestBody(required = true, content = @Content(mediaType = APPLICATION_JSON_VALUE,
                    schema = @Schema(implementation = MenuStatusPatchReq.class),
                    examples = @ExampleObject(value = """
                            {
                              "menuId": 10,
                              "status": "품절"
                            }"""))))
    @ApiResponse(responseCode = "200", description = "변경 성공 (응답 본문 없음)", content = @Content)
    @ApiErrors({ErrorCode.INVALID_MENU_UPDATE, ErrorCode.ACCESS_DENIED, ErrorCode.MENU_NOT_FOUND})
    ResponseEntity<?> updateMenuStatus(@Valid MenuStatusPatchReq request, JwtUserDetails jwtUserDetails);

    // 사장 - 삭제
    @Operation(tags = SwaggerTags.MENU_OWNER, summary = "메뉴 카테고리 삭제",
            description = """
                    카테고리를 삭제합니다. 여러 개를 한 번에 삭제할 수 있습니다.
                    - 메뉴가 있는 카테고리는 삭제할 수 없습니다. 숨김·품절 메뉴도 포함됩니다.
                    - 메뉴를 먼저 다른 카테고리로 옮기거나 삭제해 주세요.
                    - 하나라도 처리할 수 없으면 전체가 취소됩니다.
                    """)
    @ApiResponse(responseCode = "200", description = "삭제 성공 (응답 본문 없음)", content = @Content)
    @ApiErrors({
            ErrorCode.INVALID_MENU_CATEGORY,
            ErrorCode.ACCESS_DENIED,
            ErrorCode.STORE_NOT_FOUND,
            ErrorCode.MENU_CATEGORY_NOT_FOUND,
            ErrorCode.MENU_CATEGORY_NOT_EMPTY
    })
    ResponseEntity<?> deleteMenuCategories(
            @Parameter(description = "삭제할 카테고리 ID 목록. 예: ids=1,2,3", example = "[1, 2]") List<Long> ids,
            JwtUserDetails jwtUserDetails);

    @Operation(tags = SwaggerTags.MENU_OWNER, summary = "메뉴 삭제",
            description = "메뉴를 하위 옵션, 이미지와 함께 삭제합니다. 여러 개를 한 번에 삭제할 수 있고, 유저 장바구니에서도 삭제됩니다. 하나라도 처리할 수 없으면 전체가 취소됩니다.")
    @ApiResponse(responseCode = "200", description = "삭제 성공 (응답 본문 없음)", content = @Content)
    @ApiErrors({
            ErrorCode.INVALID_MENU_UPDATE,
            ErrorCode.ACCESS_DENIED,
            ErrorCode.STORE_NOT_FOUND,
            ErrorCode.MENU_NOT_FOUND
    })
    ResponseEntity<?> deleteMenus(
            @Parameter(description = "삭제할 메뉴 ID 목록. 예: ids=1,2,3", example = "[10, 11]") List<Long> ids,
            JwtUserDetails jwtUserDetails);

    @Operation(tags = SwaggerTags.MENU_OWNER, summary = "메뉴 옵션 삭제",
            description = "메뉴의 옵션을 삭제합니다. 부모 옵션을 삭제하면 선택지도 함께 삭제됩니다. 삭제된 옵션을 담은 유저 장바구니 항목도 삭제됩니다.")
    @ApiResponse(responseCode = "200", description = "삭제 성공 (응답 본문 없음)", content = @Content)
    @ApiErrors({ErrorCode.INVALID_MENU_OPTION, ErrorCode.ACCESS_DENIED, ErrorCode.MENU_NOT_FOUND})
    ResponseEntity<?> deleteMenuOptions(
            @Parameter(description = "메뉴 ID", example = "10") Long menuId,
            @Parameter(description = "삭제할 옵션 ID 목록. 예: ids=1,2", example = "[101, 102]") List<Long> ids,
            JwtUserDetails jwtUserDetails);
}

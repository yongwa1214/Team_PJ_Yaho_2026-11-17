package com.example.yaho.swagger.docs;

import com.example.yaho.swagger.annotation.ApiErrors;
import com.example.yaho.swagger.form.MultipartForms;
import com.example.yaho.swagger.constants.SwaggerTags;

import com.example.yaho.application.store.model.GetStoreDetailRes;
import com.example.yaho.application.store.model.GetStoreResOwner;
import com.example.yaho.application.store.model.GetStoreSalesReq;
import com.example.yaho.application.store.model.GetStoreSearchReq;
import com.example.yaho.application.store.model.PatchStoreOpenReq;
import com.example.yaho.application.store.model.PostStoreEventReq;
import com.example.yaho.application.store.model.PostStoreReq;
import com.example.yaho.configuration.exception.ErrorCode;
import com.example.yaho.configuration.jwt.JwtUserDetails;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Encoding;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;
import static org.springframework.http.MediaType.MULTIPART_FORM_DATA_VALUE;

// 가게 API 문서
public interface StoreDocs {

    // 유저
    @Operation(tags = SwaggerTags.STORE_USER, summary = "음식점 카테고리 목록 조회",
            description = "가게에 등록된 음식점 카테고리 값을 중복 없이 조회합니다. 받은 값은 음식점 검색의 `category`에 그대로 사용합니다. 로그인 없이 호출할 수 있습니다.")
    @SecurityRequirements
    @ApiResponse(responseCode = "200", description = "조회 성공. DB에 저장된 카테고리 값",
            content = @Content(mediaType = APPLICATION_JSON_VALUE,
                    array = @ArraySchema(schema = @Schema(type = "string")),
                    examples = @ExampleObject(value = """
                            ["01", "02", "08"]""")))
    ResponseEntity<?> getCategories();

    @Operation(tags = SwaggerTags.STORE_USER, summary = "음식점 검색",
            description = "가게 이름과 소개에서 검색어를 찾습니다. 조건을 생략하면 전체를 조회합니다. 응답 필드 이름은 snake_case입니다. 로그인 없이 호출할 수 있습니다.",
            parameters = {
                    @Parameter(name = "page", in = ParameterIn.QUERY, description = "페이지 번호 (1부터 시작)",
                            schema = @Schema(type = "integer", defaultValue = "1")),
                    @Parameter(name = "size", in = ParameterIn.QUERY, description = "한 페이지의 가게 수 (최대 100)",
                            schema = @Schema(type = "integer", defaultValue = "10")),
                    @Parameter(name = "keyword", in = ParameterIn.QUERY, description = "검색어. 예: 라멘",
                            schema = @Schema(type = "string")),
                    @Parameter(name = "category", in = ParameterIn.QUERY,
                            description = "음식점 카테고리 값. 카테고리 목록 조회 API의 응답 값을 사용",
                            schema = @Schema(type = "string")),
                    @Parameter(name = "sort", in = ParameterIn.QUERY,
                            description = "정렬 기준. name: 이름순, review: 리뷰 많은순, score: 별점 높은순",
                            schema = @Schema(type = "string", allowableValues = {"name", "review", "score"},
                                    defaultValue = "name"))
            })
    @SecurityRequirements
    @ApiResponse(responseCode = "200", description = "검색 성공. 결과가 없으면 빈 배열",
            content = @Content(mediaType = APPLICATION_JSON_VALUE, examples = @ExampleObject(value = """
                    [
                      {
                        "store_id": 1,
                        "store_name": "야호 라멘",
                        "store_address": "도쿄도 신주쿠구 니시신주쿠 1-1-1",
                        "store_address_detail": "1층",
                        "store_image": "store.jpg",
                        "store_description": "진한 돈코츠 라멘 전문점",
                        "store_phone": "03-1234-5678",
                        "store_score": 4.5,
                        "favorites_count": 12,
                        "delivery_fee": 300,
                        "min_order_price": 1000,
                        "is_open": true,
                        "is_pickup": true,
                        "review_count": 8
                      }
                    ]""")))
    ResponseEntity<?> searchStores(@Parameter(hidden = true) GetStoreSearchReq req);

    @Operation(tags = SwaggerTags.STORE_USER, summary = "가게 상세 조회",
            description = "가게 하나의 상세 정보를 조회합니다. 로그인 없이 호출할 수 있습니다.")
    @SecurityRequirements
    @ApiResponse(responseCode = "200", description = "조회 성공", content = @Content(mediaType = APPLICATION_JSON_VALUE,
            schema = @Schema(implementation = GetStoreDetailRes.class),
            examples = @ExampleObject(value = """
                    {
                      "storeId": 1,
                      "storeName": "야호 라멘",
                      "storeImage": "store.jpg",
                      "address": {
                        "postcode": "160-0023",
                        "address": "도쿄도 신주쿠구 니시신주쿠 1-1-1",
                        "addressDetail": "1층"
                      },
                      "storeDescription": "진한 돈코츠 라멘 전문점",
                      "openHours": "11:00:00",
                      "closeHours": "22:00:00",
                      "storeScore": 4.5,
                      "minOrderPrice": 1000,
                      "deliveryFee": 300,
                      "isOpen": true,
                      "isPickup": true,
                      "holidayNotice": "매주 월요일 휴무",
                      "openDate": "2026-12-01"
                    }""")))
    @ApiErrors(badRequest = "가게 정보가 없습니다.")
    ResponseEntity<?> getStoreDetail(@Parameter(description = "가게 ID", example = "1") Long storeId);

    // 사장
    @Operation(tags = SwaggerTags.STORE_OWNER, summary = "가게 등록",
            description = """
                    가게를 등록합니다. 사장 한 명당 가게는 하나만 등록할 수 있습니다.
                    `multipart/form-data`로 이미지(`img`)와 JSON(`postStoreReq`)을 보냅니다.
                    - `img`는 필수로 보내야 하지만 아직 저장되지 않습니다.
                    - 전화번호와 사업자등록번호(`licenseNum`)는 다른 가게와 중복될 수 없습니다.
                    - `holidayNotice`: 휴무 안내 문구입니다.
                    - `openDate`: 영업 시작일이며 `yyyy-MM-dd` 형식입니다.
                    """,
            requestBody = @RequestBody(required = true, content = @Content(mediaType = MULTIPART_FORM_DATA_VALUE,
                    schema = @Schema(implementation = MultipartForms.StoreCreate.class),
                    encoding = @Encoding(name = "postStoreReq", contentType = APPLICATION_JSON_VALUE))))
    @ApiResponse(responseCode = "200", description = "등록 성공 (응답 본문 없음)", content = @Content)
    @ApiErrors(value = ErrorCode.STORE_ALREADY_EXISTS, emptyBody = {401, 403})
    ResponseEntity<?> saveStore(MultipartFile img, PostStoreReq postStoreReq, JwtUserDetails jwtUserDetails);

    @Operation(tags = SwaggerTags.STORE_OWNER, summary = "내 가게 정보 조회",
            description = "로그인한 사장의 가게 정보를 조회합니다. `isCheck`는 가게 승인 상태(대기, 승인, 거부)입니다. 영업 여부와 픽업 가능 여부의 필드 이름은 `open`, `pickup`입니다.")
    @ApiResponse(responseCode = "200", description = "조회 성공", content = @Content(mediaType = APPLICATION_JSON_VALUE,
            schema = @Schema(implementation = GetStoreResOwner.class),
            examples = @ExampleObject(value = """
                    {
                      "storeId": 1,
                      "storeName": "야호 라멘",
                      "storeDescription": "진한 돈코츠 라멘 전문점",
                      "event": "12월 한정 전 메뉴 10% 할인",
                      "storePhone": "03-1234-5678",
                      "address": {
                        "postcode": "160-0023",
                        "address": "도쿄도 신주쿠구 니시신주쿠 1-1-1",
                        "addressDetail": "1층"
                      },
                      "openHours": "11:00:00",
                      "closeHours": "22:00:00",
                      "minOrderPrice": 1000,
                      "deliveryFee": 300,
                      "storeImage": "store.jpg",
                      "licenseNum": "123-45-67890",
                      "holidayNotice": "매주 월요일 휴무",
                      "openDate": "2026-12-01",
                      "favoritesCount": 12,
                      "storeScore": 4.5,
                      "open": true,
                      "pickup": true,
                      "isCheck": "승인"
                    }""")))
    @ApiErrors(badRequest = "가게 정보가 없습니다.", emptyBody = {401, 403})
    ResponseEntity<?> getStoreInfo(JwtUserDetails jwtUserDetails);

    @Operation(tags = SwaggerTags.STORE_OWNER, summary = "내 가게 정보 수정",
            description = """
                    가게 정보를 수정합니다.
                    가게 이름, 소개, 전화번호, 주소, 사업자등록번호, 휴무 안내, 영업 시작일을 수정합니다.
                    보내지 않은 항목은 기존 값이 유지되지 않으므로 모든 항목을 보내야 합니다.
                    `openDate`는 `yyyy-MM-dd` 형식입니다.
                    """,
            requestBody = @RequestBody(required = true, content = @Content(mediaType = APPLICATION_JSON_VALUE,
                    schema = @Schema(implementation = PostStoreReq.class),
                    examples = @ExampleObject(value = """
                            {
                              "storeName": "야호 라멘 신주쿠점",
                              "storeDescription": "진한 돈코츠 라멘 전문점",
                              "storePhone": "03-1234-5678",
                              "postcode": "160-0023",
                              "address": "도쿄도 신주쿠구 니시신주쿠 1-1-1",
                              "addressDetail": "2층",
                              "licenseNum": "123-45-67890",
                              "holidayNotice": "매주 월요일 휴무",
                              "openDate": "2026-12-01"
                            }"""))))
    @ApiResponse(responseCode = "200", description = "수정 성공 (응답 본문 없음)", content = @Content)
    @ApiErrors(badRequest = "가게 정보가 없습니다.", emptyBody = {401, 403})
    ResponseEntity<?> updateStoreInfo(PostStoreReq postStoreReq, JwtUserDetails jwtUserDetails);

    @Operation(tags = SwaggerTags.STORE_OWNER, summary = "가게 이벤트 등록",
            description = "내 가게의 이벤트 문구를 등록합니다. 이벤트는 하나만 저장되며, 기존 문구가 있으면 덮어씁니다.",
            requestBody = @RequestBody(required = true, content = @Content(mediaType = APPLICATION_JSON_VALUE,
                    schema = @Schema(implementation = PostStoreEventReq.class),
                    examples = @ExampleObject(value = """
                            {
                              "event": "12월 한정 전 메뉴 10% 할인"
                            }"""))))
    @ApiResponse(responseCode = "200", description = "등록 성공 (응답 본문 없음)", content = @Content)
    @ApiErrors(badRequest = "가게 정보가 없습니다.", emptyBody = {401, 403})
    ResponseEntity<?> saveStoreEvent(PostStoreEventReq req, JwtUserDetails jwtUserDetails);

    @Operation(tags = SwaggerTags.STORE_OWNER, summary = "가게 이벤트 수정",
            description = "내 가게의 이벤트 문구를 수정합니다. `event`를 null로 보내면 이벤트가 지워집니다.",
            requestBody = @RequestBody(required = true, content = @Content(mediaType = APPLICATION_JSON_VALUE,
                    schema = @Schema(implementation = PostStoreEventReq.class),
                    examples = {
                            @ExampleObject(name = "문구 수정", value = """
                                    {
                                      "event": "신년 맞이 음료 무료 제공"
                                    }"""),
                            @ExampleObject(name = "이벤트 지우기", value = """
                                    {
                                      "event": null
                                    }""")
                    })))
    @ApiResponse(responseCode = "200", description = "수정 성공 (응답 본문 없음)", content = @Content)
    @ApiErrors(badRequest = "가게 정보가 없습니다.", emptyBody = {401, 403})
    ResponseEntity<?> updateStoreEvent(PostStoreEventReq req, JwtUserDetails jwtUserDetails);

    @Operation(tags = SwaggerTags.STORE_OWNER, summary = "가게 영업 상태 변경",
            description = "내 가게를 영업중(`true`) 또는 영업 종료(`false`)로 바꿉니다. 영업중이 아니면 유저가 주문할 수 없습니다. `isPickup`으로 방문 수령 가능 여부를 바꿉니다. `false`면 직접수령 주문을 받지 않습니다. 둘 중 하나 이상을 보내며, 생략한 값은 유지합니다.",
            requestBody = @RequestBody(required = true, content = @Content(mediaType = APPLICATION_JSON_VALUE,
                    schema = @Schema(implementation = PatchStoreOpenReq.class),
                    examples = @ExampleObject(value = """
                            {
                              "isOpen": true,
                              "isPickup": true
                            }"""))))
    @ApiResponse(responseCode = "200", description = "변경 성공 (응답 본문 없음)", content = @Content)
    @ApiErrors(badRequest = {"영업 상태를 입력해주세요.", "가게 정보가 없습니다."}, emptyBody = {401, 403})
    ResponseEntity<?> updateStoreOpen(PatchStoreOpenReq req, JwtUserDetails jwtUserDetails);

    @Operation(tags = SwaggerTags.STORE_OWNER, summary = "내 가게 매출 조회",
            description = """
                    기간 내 매출을 일별 또는 월별로 조회합니다. 주문이 없는 날짜는 결과에 포함되지 않습니다.
                    - 주문 총액(`total_price`)의 합계이며, 취소되었거나 결제되지 않은 주문도 포함됩니다.
                    """,
            parameters = {
                    @Parameter(name = "startDate", in = ParameterIn.QUERY, required = true, description = "조회 시작일",
                            schema = @Schema(type = "string", format = "date"), example = "2026-12-01"),
                    @Parameter(name = "endDate", in = ParameterIn.QUERY, required = true, description = "조회 종료일 (당일 포함)",
                            schema = @Schema(type = "string", format = "date"), example = "2026-12-31"),
                    @Parameter(name = "period", in = ParameterIn.QUERY, required = true,
                            description = "DAILY: 일별, MONTHLY: 월별",
                            schema = @Schema(type = "string", allowableValues = {"DAILY", "MONTHLY"}))
            })
    @ApiResponse(responseCode = "200", description = "조회 성공. sales_date는 UTC 기준으로 표시됨",
            content = @Content(mediaType = APPLICATION_JSON_VALUE, examples = @ExampleObject(value = """
                    [
                      {
                        "sales_date": "2026-12-22T15:00:00.000Z",
                        "total_sales": 28600,
                        "order_count": 10
                      },
                      {
                        "sales_date": "2026-12-23T15:00:00.000Z",
                        "total_sales": 15400,
                        "order_count": 6
                      }
                    ]""")))
    @ApiErrors(badRequest = {
            "본인 가게만 조회할 수 있습니다.",
            "조회 시작일과 종료일을 입력해주세요.",
            "시작일은 종료일보다 늦을 수 없습니다.",
            "조회 방식은 DAILY 또는 MONTHLY만 가능합니다."
    }, emptyBody = {401, 403})
    ResponseEntity<?> getStoreSales(@Parameter(description = "본인 가게 ID", example = "1") Long storeId,
                                    @Parameter(hidden = true) GetStoreSalesReq req,
                                    JwtUserDetails jwtUserDetails);
}

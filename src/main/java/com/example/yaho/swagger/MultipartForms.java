
package com.example.yaho.swagger;

import com.example.yaho.application.menu.model.menu.MenuPostReq;
import com.example.yaho.application.menu.model.menu.MenuPutReq;
import com.example.yaho.application.store.model.PostStoreReq;
import io.swagger.v3.oas.annotations.media.Schema;

// 이미지와 JSON을 함께 보내는 API의 요청 형식.
// Swagger 문서용이며 실제 요청 처리에는 사용하지 않는다.
public final class MultipartForms {

    private MultipartForms() {
    }

    @Schema(name = "MenuCreateForm")
    public record MenuCreate(
            @Schema(description = "메뉴 이미지 (선택)", type = "string", format = "binary")
            String img,
            @Schema(description = "메뉴 정보 (application/json)",
                    requiredMode = Schema.RequiredMode.REQUIRED,
                    example = """
                    {
                      "mcId": 1,
                      "menuName": "돈코츠 라멘",
                      "menuDescription": "12시간 우려낸 진한 돼지 뼈 육수",
                      "price": 980,
                      "status": "판매중",
                      "options": [
                        {
                          "optionName": "토핑 추가",
                          "isRequired": false,
                          "children": [
                            { "optionName": "차슈 추가", "optionPrice": 200 },
                            { "optionName": "반숙 계란", "optionPrice": 100 }
                          ]
                        }
                      ]
                    }""")
            MenuPostReq request
    ) {
    }

    @Schema(name = "MenuUpdateForm")
    public record MenuUpdate(
            @Schema(description = "새 메뉴 이미지. 보내지 않으면 기존 이미지를 유지한다.",
                    type = "string", format = "binary")
            String img,
            @Schema(description = "메뉴 정보 (application/json)",
                    requiredMode = Schema.RequiredMode.REQUIRED,
                    example = """
                    {
                      "menuId": 10,
                      "mcId": 1,
                      "menuName": "특제 돈코츠 라멘",
                      "menuDescription": "차슈를 두 배로 올린 라멘",
                      "price": 1280,
                      "status": "판매중"
                    }""")
            MenuPutReq request
    ) {
    }

    @Schema(name = "StoreCreateForm")
    public record StoreCreate(
            @Schema(description = "가게 이미지", type = "string", format = "binary",
                    requiredMode = Schema.RequiredMode.REQUIRED)
            String img,

            @Schema(description = "가게 정보 (application/json)",
                    requiredMode = Schema.RequiredMode.REQUIRED,
                    example = """
                    {
                      "storeName": "야호 라멘",
                      "storeDescription": "진한 돈코츠 라멘 전문점",
                      "storePhone": "03-1234-5678",
                      "postcode": "160-0023",
                      "address": "도쿄도 신주쿠구 니시신주쿠 1-1-1",
                      "addressDetail": "1층",
                      "licenseNum": "123-45-67890",
                      "holidayNotice": "매주 월요일 휴무",
                      "openDate": "2026-12-01"
                    }""")
            PostStoreReq postStoreReq
    ) {
    }
}

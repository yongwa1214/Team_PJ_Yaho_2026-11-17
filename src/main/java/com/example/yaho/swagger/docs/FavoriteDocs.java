package com.example.yaho.swagger.docs;

import com.example.yaho.swagger.annotation.ApiErrors;
import com.example.yaho.swagger.constants.SwaggerTags;

import com.example.yaho.application.favorite.model.FavoriteRequestDto;
import com.example.yaho.configuration.jwt.JwtUserDetails;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.Map;

import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

// 즐겨찾기 API 문서
public interface FavoriteDocs {

    @Operation(tags = SwaggerTags.FAVORITE_USER, summary = "즐겨찾기 등록/해제",
            description = "즐겨찾기에 없는 가게면 등록하고, 이미 있으면 해제합니다. 로그인이 필요합니다.",
            requestBody = @RequestBody(required = true, content = @Content(mediaType = APPLICATION_JSON_VALUE,
                    schema = @Schema(implementation = FavoriteRequestDto.class),
                    examples = @ExampleObject(value = """
                            {
                              "storeId": 1
                            }"""))))
    @ApiResponse(responseCode = "200", description = "처리 후 상태. true면 등록됨, false면 해제됨",
            content = @Content(mediaType = APPLICATION_JSON_VALUE, schema = @Schema(implementation = Boolean.class),
                    examples = {
                            @ExampleObject(name = "등록됨", value = "true"),
                            @ExampleObject(name = "해제됨", value = "false")
                    }))
    @ApiErrors(emptyBody = 401)
    ResponseEntity<Boolean> toggleFavorite(FavoriteRequestDto requestDto, JwtUserDetails jwtUserDetails);

    @Operation(tags = SwaggerTags.FAVORITE_USER, summary = "내 즐겨찾기 목록 조회",
            description = "즐겨찾기한 가게를 최근 등록순으로 조회합니다. 필드 이름은 snake_case입니다. 로그인이 필요합니다.")
    @ApiResponse(responseCode = "200", description = "조회 성공", content = @Content(mediaType = APPLICATION_JSON_VALUE,
            examples = @ExampleObject(value = """
                    [
                      {
                        "favorite_id": 3,
                        "created_at": "2026-12-20T03:30:00.000Z",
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
                        "is_pickup": true
                      }
                    ]""")))
    @ApiErrors(emptyBody = 401)
    ResponseEntity<List<Map<String, Object>>> getFavoriteList(JwtUserDetails jwtUserDetails);
}

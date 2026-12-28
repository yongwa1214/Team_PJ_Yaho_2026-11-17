package com.example.yaho.swagger.docs;

import com.example.yaho.swagger.constants.SwaggerTags;

import com.example.yaho.application.map.model.NominatimResponseDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;

import java.util.List;

import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

// 지도 API 문서
public interface MapDocs {

    @Operation(tags = SwaggerTags.MAP_COMMON, summary = "주소로 좌표 검색",
            description = "주소를 위도(`lat`)와 경도(`lon`)로 바꿉니다. 외부 서비스인 Nominatim을 사용하며, 결과는 최대 1건입니다. 로그인 없이 호출할 수 있습니다.")
    @SecurityRequirements
    @ApiResponse(responseCode = "200", description = "검색 성공. 결과가 없으면 빈 배열", content = @Content(
            mediaType = APPLICATION_JSON_VALUE,
            array = @ArraySchema(schema = @Schema(implementation = NominatimResponseDto.class)),
            examples = @ExampleObject(value = """
                    [
                      {
                        "place_id": 258361204,
                        "lat": "35.6812996",
                        "lon": "139.7670658",
                        "display_name": "東京駅, 丸の内一丁目, 千代田区, 東京都, 100-0005, 日本"
                      }
                    ]""")))
    List<NominatimResponseDto> searchAddress(
            @Parameter(description = "검색할 주소", example = "東京都千代田区丸の内1丁目") String address);
}

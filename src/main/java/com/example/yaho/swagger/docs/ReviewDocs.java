package com.example.yaho.swagger.docs;

import com.example.yaho.swagger.annotation.ApiErrors;
import com.example.yaho.swagger.constants.SwaggerTags;

import com.example.yaho.application.review.model.ReviewCreateRequest;
import com.example.yaho.application.review.model.ReviewReplyRequest;
import com.example.yaho.application.review.model.ReviewUpdateRequest;
import com.example.yaho.application.review.model.StoreReviewResponse;
import com.example.yaho.configuration.jwt.JwtUserDetails;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import org.springframework.http.ResponseEntity;

import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

// 리뷰 API 문서
public interface ReviewDocs {

    // 유저
    @Operation(tags = SwaggerTags.REVIEW_USER, summary = "리뷰 작성",
            description = "완료된 본인 주문에 리뷰를 작성합니다. 주문 하나에 리뷰는 하나만 작성할 수 있습니다. 별점은 1~5점, 내용은 10~200자입니다.",
            requestBody = @RequestBody(required = true, content = @Content(mediaType = APPLICATION_JSON_VALUE,
                    schema = @Schema(implementation = ReviewCreateRequest.class),
                    examples = @ExampleObject(value = """
                            {
                              "orderId": 25,
                              "score": 5,
                              "userComment": "국물이 진하고 정말 맛있었어요!"
                            }"""))))
    @ApiResponse(responseCode = "201", description = "작성 성공 (응답 본문 없음)", content = @Content)
    @ApiErrors(badRequest = {
            "로그인이 필요한 요청입니다.",
            "주문 ID는 필수입니다.",
            "별점은 필수입니다.",
            "별점은 1점 이상어야 합니다.",
            "별점은 5점이하여야 합니다.",
            "리뷰 내용은 필수입니다.",
            "리뷰 내용은 10자 이상 200자 이하로 입력해야 합니다.",
            "해당 주문이 존재하지 않거나 본인의 주문이 아닙니다.",
            "완료(3) 상태인 주문만 리뷰를 작성할 수 있습니다.",
            "이미 리뷰를 작성한 주문입니다."
    })
    ResponseEntity<Void> createReview(JwtUserDetails jwtUserDetails, ReviewCreateRequest request);

    @Operation(tags = SwaggerTags.REVIEW_USER, summary = "리뷰 수정",
            description = "본인이 작성한 리뷰의 별점과 내용을 수정합니다.",
            requestBody = @RequestBody(required = true, content = @Content(mediaType = APPLICATION_JSON_VALUE,
                    schema = @Schema(implementation = ReviewUpdateRequest.class),
                    examples = @ExampleObject(value = """
                            {
                              "score": 4,
                              "userComment": "맛있었지만 배달이 조금 늦었어요."
                            }"""))))
    @ApiResponse(responseCode = "200", description = "수정 성공 (응답 본문 없음)", content = @Content)
    @ApiErrors(badRequest = {
            "로그인이 필요한 요청입니다.",
            "별점은 필수입니다.",
            "별점은 1점 이상이어야 합니다.",
            "별점은 5점 이하여야 합니다.",
            "리뷰 내용은 필수입니다.",
            "리뷰 내용은 10자 이상 200자 이하로 입력해야 합니다.",
            "해당 리뷰가 존재하지 않습니다.",
            "본인이 작성한 리뷰만 수정할 수 있습니다."
    })
    ResponseEntity<?> updateReview(JwtUserDetails jwtUserDetails,
                                   @Parameter(description = "리뷰 ID", example = "7") Long reviewId,
                                   ReviewUpdateRequest request);

    @Operation(tags = SwaggerTags.REVIEW_USER, summary = "리뷰 삭제",
            description = "본인이 작성한 리뷰를 삭제합니다. 삭제한 리뷰는 복구할 수 없습니다.")
    @ApiResponse(responseCode = "200", description = "삭제 성공 (응답 본문 없음)", content = @Content)
    @ApiErrors(badRequest = {
            "로그인이 필요한 요청입니다.",
            "해당 리뷰가 존재하지 않습니다.",
            "본인이 작성한 리뷰만 삭제할 수 있습니다."
    })
    ResponseEntity<?> deleteReview(JwtUserDetails jwtUserDetails,
                                   @Parameter(description = "리뷰 ID", example = "7") Long reviewId);

    @Operation(tags = SwaggerTags.REVIEW_USER, summary = "가게 리뷰 목록 조회",
            description = "가게의 평균 별점, 전체 리뷰 수, 리뷰 목록을 조회합니다. 숨김 처리된 리뷰는 제외됩니다. 로그인 없이 호출할 수 있습니다.")
    @SecurityRequirements
    @ApiResponse(responseCode = "200", description = "조회 성공. 리뷰가 없으면 averageScore는 0.0",
            content = @Content(mediaType = APPLICATION_JSON_VALUE,
                    schema = @Schema(implementation = StoreReviewResponse.class),
                    examples = @ExampleObject(value = """
                            {
                              "averageScore": 4.5,
                              "totalCount": 2,
                              "reviews": [
                                {
                                  "reviewId": 7,
                                  "reviewerName": "홍길동",
                                  "score": 5,
                                  "userComment": "국물이 진하고 정말 맛있었어요!",
                                  "ownerComment": "감사합니다. 또 방문해 주세요!",
                                  "createdAt": "2026-12-20T12:30:00"
                                },
                                {
                                  "reviewId": 6,
                                  "reviewerName": "김야호",
                                  "score": 4,
                                  "userComment": "맛있었지만 배달이 조금 늦었어요.",
                                  "createdAt": "2026-12-19T18:05:00"
                                }
                              ]
                            }""")))
    ResponseEntity<?> getStoreReviews(
            @Parameter(description = "가게 ID", example = "1") Long storeId,
            @Parameter(description = "정렬 기준. latest: 최신순, ratingDesc: 별점 높은순, ratingAsc: 별점 낮은순",
                    schema = @Schema(type = "string", allowableValues = {"latest", "ratingDesc", "ratingAsc"},
                            defaultValue = "latest")) String sort,
            @Parameter(description = "페이지 번호 (1부터 시작)", example = "1") int page,
            @Parameter(description = "한 페이지의 리뷰 수", example = "10") int pageSize);

    // 사장
    @Operation(tags = SwaggerTags.REVIEW_OWNER, summary = "리뷰 답글 등록/수정/삭제",
            description = "본인 가게의 리뷰에 답글을 답니다. 이미 답글이 있으면 덮어쓰고, 빈 값을 보내면 답글을 삭제합니다.",
            requestBody = @RequestBody(required = true, content = @Content(mediaType = APPLICATION_JSON_VALUE,
                    schema = @Schema(implementation = ReviewReplyRequest.class),
                    examples = {
                            @ExampleObject(name = "답글 등록/수정", value = """
                                    {
                                      "ownerComment": "감사합니다. 또 방문해 주세요!"
                                    }"""),
                            @ExampleObject(name = "답글 삭제", value = """
                                    {
                                      "ownerComment": ""
                                    }""")
                    })))
    @ApiResponse(responseCode = "200", description = "처리 성공 (응답 본문 없음)", content = @Content)
    @ApiErrors(badRequest = {
            "로그인이 필요한 요청입니다.",
            "해당 리뷰가 존재하지 않습니다.",
            "해당 가게의 사장님만 답글을 등록하거나 삭제할 수 있습니다."
    })
    ResponseEntity<?> replyReview(JwtUserDetails jwtUserDetails,
                                  @Parameter(description = "리뷰 ID", example = "7") Long reviewId,
                                  ReviewReplyRequest request);
}

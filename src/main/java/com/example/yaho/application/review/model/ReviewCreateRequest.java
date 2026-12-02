package com.example.yaho.application.review.model;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ReviewCreateRequest {
    @NotNull(message = "주문 ID는 필수입니다.")
    private Long orderId;

    @NotNull(message = "별점은 필수입니다.")
    @Min(value = 1, message = "별점은 1점 이상어야 합니다.")
    @Max(value = 5, message = "별점은 5점이하여야 합니다.")
    private Integer score;

    @NotBlank(message = "리뷰 내용은 필수입니다.")
    @Size(min = 10, max = 200, message = "리뷰 내용은 10자 이상 200자 이하로 입력해야 합니다.")
    private String userComment;
}

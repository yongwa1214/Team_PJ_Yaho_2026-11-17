package com.example.yaho.application.review.model;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@NotBlank
public class ReviewReplyRequest {
    private String ownerComment;
}

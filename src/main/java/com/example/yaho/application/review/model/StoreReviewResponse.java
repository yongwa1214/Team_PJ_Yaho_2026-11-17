package com.example.yaho.application.review.model;

import lombok.*;

import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StoreReviewResponse {
    private Double averageScore;
    private Integer totalCount;
    private List<StoreReviewItem> reviews;
}

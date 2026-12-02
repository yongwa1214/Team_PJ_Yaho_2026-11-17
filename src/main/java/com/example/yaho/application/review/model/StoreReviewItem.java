package com.example.yaho.application.review.model;

import aQute.bnd.annotation.headers.BundleLicense;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StoreReviewItem {
    private Long reviewId;
    private String reviewerName;
    private Integer score;
    private String userComment;
    private String ownerComment;
    private LocalDateTime createdAt;
}

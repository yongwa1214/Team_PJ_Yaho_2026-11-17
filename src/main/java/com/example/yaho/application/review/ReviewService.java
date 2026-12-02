package com.example.yaho.application.review;

import com.example.yaho.application.review.model.ReviewCreateRequest;
import com.example.yaho.application.review.model.StoreReviewItem;
import com.example.yaho.application.review.model.StoreReviewResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReviewService {

    private final ReviewMapper reviewMapper;

    public void createReview(Long userId, ReviewCreateRequest request) {
        String orderStatus = reviewMapper.findOrderStatusByOrderIdAndUserId(request.getOrderId(), userId);
        if (orderStatus == null) {
            throw new IllegalArgumentException("해당 주문이 존재하지 않거나 본인의 주문이 아닙니다.");
        }
        if (!"3".equals(orderStatus)) {
            throw new IllegalArgumentException("완료(3) 상태인 주문만 리뷰를 작성할 수 있습니다.");
        }

        int existingCount = reviewMapper.countByOrderId(request.getOrderId());
        if (existingCount > 0) {
            throw new IllegalArgumentException("이미 리뷰를 작성한 주문입니다.");
        }

        reviewMapper.insertReview(userId, request);
    }

    public StoreReviewResponse getStoreReviews(Long storeId, String sort) {
        List<StoreReviewItem> reviews = reviewMapper.findStoreReviews(storeId, sort);
        if (reviews == null) {
            reviews = Collections.emptyList();
        }

        int totalCount = reviews.size();
        double averageScore = 0.0;
        if (totalCount > 0) {
            int sum = 0;
            for (StoreReviewItem item : reviews) {
                sum += item.getScore() != null ? item.getScore() : 0;
            }
            double rawAvg = (double) sum / totalCount;
            averageScore = Math.round(rawAvg * 10.0) / 10.0;
        }

        return StoreReviewResponse.builder()
                .averageScore(averageScore)
                .totalCount(totalCount)
                .reviews(reviews)
                .build();
    }
}
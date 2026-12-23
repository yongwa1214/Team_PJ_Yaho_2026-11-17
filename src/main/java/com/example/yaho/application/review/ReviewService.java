package com.example.yaho.application.review;

import com.example.yaho.application.review.model.*;
import com.example.yaho.configuration.enumCode.model.order.EnumOrderStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReviewService {

    private final ReviewMapper reviewMapper;

    public void replyReview(Long userId, Long reviewId, ReviewReplyRequest request) {
        Long storeOwnerId = reviewMapper.findStoreOwnerIdByReviewId(reviewId);
        if (storeOwnerId == null) {
            throw new IllegalArgumentException("해당 리뷰가 존재하지 않습니다.");
        }
        if (!storeOwnerId.equals(userId)) {
            throw new IllegalArgumentException("해당 가게의 사장님만 답글을 등록하거나 삭제할 수 있습니다.");
        }

        String rawComment = request != null ? request.getOwnerComment() : null;
        String normalizedComment = (rawComment == null || rawComment.trim().isEmpty())
                ? null
                : rawComment.trim();

        reviewMapper.softdeleteReview(reviewId, normalizedComment);
    }

    public void deleteReview(Long userId, Long reviewId){
        Long writerId = reviewMapper.findUserIdByReviewId(reviewId);
        if (writerId == null){
            throw  new IllegalArgumentException("해당 리뷰가 존재하지 않습니다.");
        }
        if (!writerId.equals(userId)){
            throw new IllegalArgumentException("본인이 작성한 리뷰만 삭제할 수 있습니다.");
        }
        reviewMapper.deleteReview(reviewId);
    }

    public void updateReview(Long userId, Long reviewId, ReviewUpdateRequest request) {
        Long writerId = reviewMapper.findUserIdByReviewId(reviewId);
        if (writerId == null) {
            throw new IllegalArgumentException("해당 리뷰가 존재하지 않습니다.");
        }
        if (!writerId.equals(userId)) {
            throw new IllegalArgumentException("본인이 작성한 리뷰만 수정할 수 있습니다.");
        }

        reviewMapper.updateReview(reviewId, request);
    }

    public void createReview(Long userId, ReviewCreateRequest request) {
        String orderStatus = reviewMapper.findOrderStatusByOrderIdAndUserId(request.getOrderId(), userId);
        if (orderStatus == null) {
            throw new IllegalArgumentException("해당 주문이 존재하지 않거나 본인의 주문이 아닙니다.");
        }
        if (!EnumOrderStatus.COMPLETED.getCode().equals(orderStatus)) {
            throw new IllegalArgumentException("완료(3) 상태인 주문만 리뷰를 작성할 수 있습니다.");
        }

        int existingCount = reviewMapper.countByOrderId(request.getOrderId());
        if (existingCount > 0) {
            throw new IllegalArgumentException("이미 리뷰를 작성한 주문입니다.");
        }

        reviewMapper.insertReview(userId, request);
    }

    public StoreReviewResponse getStoreReviews(Long storeId, String sort, int page, int size) {
        int safePage = Math.max(page, 1);
        int safeSize = Math.max(size, 1);
        int offset = (safePage - 1) * safeSize;

        List<StoreReviewItem> reviews = reviewMapper.findStoreReviews(storeId, sort, safeSize, offset);
        if (reviews == null) {
            reviews = Collections.emptyList();
        }

        List<Integer> allScores = reviewMapper.findStoreReviewScores(storeId);
        int totalCount = allScores != null ? allScores.size() : 0;
        double averageScore = 0.0;
        if (totalCount > 0) {
            int sum = 0;
            for (Integer score : allScores) {
                sum += score != null ? score : 0;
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
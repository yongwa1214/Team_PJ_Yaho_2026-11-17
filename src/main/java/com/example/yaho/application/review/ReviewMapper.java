package com.example.yaho.application.review;

import com.example.yaho.application.review.model.ReviewCreateRequest;
import com.example.yaho.application.review.model.ReviewUpdateRequest;
import com.example.yaho.application.review.model.StoreReviewItem;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.web.bind.annotation.DeleteMapping;

import java.util.List;

@Mapper
public interface ReviewMapper {

    Long findStoreOwnerIdByReviewId(Long reviewId);

    int softdeleteReview(Long reviewId, String ownerComment);

    int deleteReview( Long reviewId);

    int updateReview( Long reviewId, ReviewUpdateRequest request);

    Long findUserIdByReviewId(Long reviewId);

    List<StoreReviewItem> findStoreReviews(
            Long storeId,
            String sort,
            int limit,
            int offset);

    List<Integer> findStoreReviewScores( Long storeId);

    String findOrderStatusByOrderIdAndUserId( Long orderId,  Long userId);

    int countByOrderId( Long orderId);

    int insertReview( Long userId, ReviewCreateRequest request);
}
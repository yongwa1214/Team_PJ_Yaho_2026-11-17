package com.example.yaho.application.review;

import com.example.yaho.application.review.model.ReviewCreateRequest;
import com.example.yaho.application.review.model.StoreReviewItem;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ReviewMapper {

    List<StoreReviewItem> findStoreReviews( Long storeId,  String sort);

    String findOrderStatusByOrderIdAndUserId( Long orderId,  Long userId);

    int countByOrderId( Long orderId);

    int insertReview( Long userId, ReviewCreateRequest request);
}
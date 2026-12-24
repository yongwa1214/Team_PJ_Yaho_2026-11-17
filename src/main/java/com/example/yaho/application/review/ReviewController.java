package com.example.yaho.application.review;

import com.example.yaho.application.review.model.ReviewCreateRequest;
import com.example.yaho.application.review.model.ReviewReplyRequest;
import com.example.yaho.application.review.model.ReviewUpdateRequest;
import com.example.yaho.application.review.model.StoreReviewResponse;
import com.example.yaho.configuration.jwt.JwtUserDetails;
import com.example.yaho.swagger.docs.ReviewDocs;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
public class ReviewController implements ReviewDocs {
    private final ReviewService reviewService;


    @DeleteMapping("/review/{reviewId}")
    public ResponseEntity<?> deleteReview(
            @AuthenticationPrincipal JwtUserDetails jwtUserDetails,
            @PathVariable Long reviewId
    ){
        if (jwtUserDetails == null){
            throw new IllegalArgumentException("로그인이 필요한 요청입니다.");
        }

        reviewService.deleteReview(jwtUserDetails.getUserId(),reviewId);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/review/{reviewId}/reply")
    public ResponseEntity<?> replyReview(
            @AuthenticationPrincipal JwtUserDetails jwtUserDetails,
            @PathVariable Long reviewId,
            @RequestBody ReviewReplyRequest request
    ){
        if (jwtUserDetails == null){
            throw new IllegalArgumentException("로그인이 필요한 요청입니다.");
        }

        reviewService.replyReview(jwtUserDetails.getUserId(), reviewId, request);
        return ResponseEntity.ok().build();
    }


    @PutMapping("/review/{reviewId}")
    public ResponseEntity<?> updateReview(
            @AuthenticationPrincipal JwtUserDetails jwtUserDetails,
            @PathVariable Long reviewId,
            @Valid @RequestBody ReviewUpdateRequest request
    ){
        if (jwtUserDetails == null){
            throw new IllegalArgumentException("로그인이 필요한 요청입니다.");
        }
        reviewService.updateReview(jwtUserDetails.getUserId(),reviewId, request);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/review")
    public ResponseEntity<Void> createReview(
            @AuthenticationPrincipal JwtUserDetails jwtUserDetails,
            @Valid @RequestBody ReviewCreateRequest request
    ) {
        if (jwtUserDetails == null) {
            throw new IllegalArgumentException("로그인이 필요한 요청입니다.");
        }
        reviewService.createReview(jwtUserDetails.getUserId(), request);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @GetMapping("/store/{storeId}/reviews")
    public ResponseEntity<?> getStoreReviews(
            @PathVariable Long storeId,
            @RequestParam(defaultValue = "latest") String sort,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize){
        StoreReviewResponse response = reviewService.getStoreReviews(storeId, sort, page, pageSize);
        return ResponseEntity.ok(response);
    }

}
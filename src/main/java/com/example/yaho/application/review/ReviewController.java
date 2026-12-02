package com.example.yaho.application.review;

import com.example.yaho.application.review.model.ReviewCreateRequest;
import com.example.yaho.application.review.model.StoreReviewResponse;
import com.example.yaho.configuration.jwt.JwtUserDetails;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
public class ReviewController {
    private final ReviewService reviewService;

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
            @RequestParam(defaultValue = "latest") String sort){
        StoreReviewResponse response = reviewService.getStoreReviews(storeId, sort);
        return ResponseEntity.ok(response);
    }

}
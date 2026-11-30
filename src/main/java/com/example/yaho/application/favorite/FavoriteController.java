package com.example.yaho.application.favorite;

import com.example.yaho.application.favorite.model.FavoriteRequestDto;

import com.example.yaho.configuration.jwt.JwtUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/favorite")
@RequiredArgsConstructor
public class FavoriteController {

    private final FavoriteService favoriteService;

    //TODO :추후 로그인 인증
    // 로그인한 사용자 ID 가져오기

    // 즐겨찾기 등록 및 해제
    @PostMapping
    public ResponseEntity<Boolean> toggleFavorite(
            @RequestBody FavoriteRequestDto requestDto,
            @AuthenticationPrincipal JwtUserDetails jwtUserDetails) {

        Long userId = jwtUserDetails.getUserId();

        boolean result = favoriteService.toggleFavorite(
                userId,
                requestDto.getStoreId()
        );

        return ResponseEntity.ok(result);
    }

    // 즐겨찾기 목록 조회
    @GetMapping
    public ResponseEntity<List<Map<String, Object>>> getFavoriteList(@AuthenticationPrincipal JwtUserDetails jwtUserDetails) {

        Long userId = jwtUserDetails.getUserId();

        return ResponseEntity.ok(
                favoriteService.getFavoriteList(userId)
        );
    }

}
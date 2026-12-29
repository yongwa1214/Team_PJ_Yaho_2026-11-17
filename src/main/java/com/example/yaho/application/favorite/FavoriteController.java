
package com.example.yaho.application.favorite;

import com.example.yaho.application.favorite.model.FavoriteRequestDto;
import com.example.yaho.configuration.jwt.JwtUserDetails;
import com.example.yaho.swagger.docs.FavoriteDocs;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;


import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/favorite")
@RequiredArgsConstructor
public class FavoriteController implements FavoriteDocs {

    private final FavoriteService favoriteService;

    // 즐겨찾기 등록 및 해제 (로그인 필수)
    @PostMapping
    public ResponseEntity<Boolean> toggleFavorite(
            @RequestBody FavoriteRequestDto requestDto,
            @AuthenticationPrincipal JwtUserDetails jwtUserDetails) {

        // 로그인 확인
        if (jwtUserDetails == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        Long userId = jwtUserDetails.getUserId();

        boolean result = favoriteService.toggleFavorite(
                userId,
                requestDto.getStoreId()
        );

        return ResponseEntity.ok(result);
    }

    // 즐겨찾기 목록 조회 (로그인 필수)
    @GetMapping
    public ResponseEntity<List<Map<String, Object>>> getFavoriteList(
            @AuthenticationPrincipal JwtUserDetails jwtUserDetails) {

        // 로그인 확인
        if (jwtUserDetails == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        Long userId = jwtUserDetails.getUserId();

        return ResponseEntity.ok(
                favoriteService.getFavoriteList(userId)
        );
    }
}

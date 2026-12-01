
package com.example.yaho.application.store;

import com.example.yaho.application.store.model.GetStoreSearchReq;
import com.example.yaho.application.store.model.PostStoreReq;
import com.example.yaho.application.store.model.PostStoreEventReq;
import com.example.yaho.application.store.model.PatchStoreOpenReq;
import com.example.yaho.configuration.enumCode.model.user.EnumUserRole;
import com.example.yaho.configuration.jwt.JwtUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/store")
@RequiredArgsConstructor
public class StoreController {

    private final StoreService storeService;

    // OWNER 로그인 확인
    private ResponseEntity<?> checkOwner(JwtUserDetails jwtUserDetails) {

        // 로그인하지 않은 경우
        if (jwtUserDetails == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        // OWNER가 아닌 경우
        if (jwtUserDetails.getRole() != EnumUserRole.OWNER) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        return null;
    }

    // 음식점 등록 (OWNER 로그인 필수)
    @PostMapping("/info")
    public ResponseEntity<?> saveStore(
            @RequestPart MultipartFile img,
            @RequestPart PostStoreReq postStoreReq,
            @AuthenticationPrincipal JwtUserDetails jwtUserDetails) {

        ResponseEntity<?> authError = checkOwner(jwtUserDetails);
        if (authError != null) {
            return authError;
        }

        storeService.saveStore(postStoreReq, jwtUserDetails.getUserId());
        return ResponseEntity.status(HttpStatus.OK).build();
    }

    // 가게 정보 조회 (OWNER 로그인 필수)
    @GetMapping("/info")
    public ResponseEntity<?> getStoreInfo(
            @AuthenticationPrincipal JwtUserDetails jwtUserDetails) {

        ResponseEntity<?> authError = checkOwner(jwtUserDetails);
        if (authError != null) {
            return authError;
        }

        return ResponseEntity.ok(
                storeService.getStoreInfo(jwtUserDetails.getUserId())
        );
    }

    // 가게 정보 수정 (OWNER 로그인 필수)
    @PutMapping("/info")
    public ResponseEntity<?> updateStoreInfo(
            @RequestBody PostStoreReq postStoreReq,
            @AuthenticationPrincipal JwtUserDetails jwtUserDetails) {

        ResponseEntity<?> authError = checkOwner(jwtUserDetails);
        if (authError != null) {
            return authError;
        }

        storeService.updateStoreInfo(postStoreReq, jwtUserDetails.getUserId());
        return ResponseEntity.ok().build();
    }

    // 이벤트 등록 (OWNER 로그인 필수)
    @PostMapping("/event")
    public ResponseEntity<?> saveStoreEvent(
            @RequestBody PostStoreEventReq req,
            @AuthenticationPrincipal JwtUserDetails jwtUserDetails) {

        ResponseEntity<?> authError = checkOwner(jwtUserDetails);
        if (authError != null) {
            return authError;
        }

        storeService.saveStoreEvent(req, jwtUserDetails.getUserId());
        return ResponseEntity.ok().build();
    }

    // 이벤트 수정 (OWNER 로그인 필수)
    @PutMapping("/event")
    public ResponseEntity<?> updateStoreEvent(
            @RequestBody PostStoreEventReq req,
            @AuthenticationPrincipal JwtUserDetails jwtUserDetails) {

        ResponseEntity<?> authError = checkOwner(jwtUserDetails);
        if (authError != null) {
            return authError;
        }

        storeService.updateStoreEvent(req, jwtUserDetails.getUserId());
        return ResponseEntity.ok().build();
    }

    // 가게 영업 상태 변경 (OWNER 로그인 필수)
    @PatchMapping("/event")
    public ResponseEntity<?> updateStoreOpen(
            @RequestBody PatchStoreOpenReq req,
            @AuthenticationPrincipal JwtUserDetails jwtUserDetails) {

        ResponseEntity<?> authError = checkOwner(jwtUserDetails);
        if (authError != null) {
            return authError;
        }

        storeService.updateStoreOpen(req, jwtUserDetails.getUserId());
        return ResponseEntity.ok().build();
    }

    // 음식점 카테고리 조회 (로그인 불필요)
    @GetMapping("/category")
    public ResponseEntity<?> getCategories() {
        return ResponseEntity.ok(storeService.getCategories());
    }

    // 음식점 검색 (로그인 불필요)
    @GetMapping("/search")
    public ResponseEntity<?> searchStores(
            @ModelAttribute GetStoreSearchReq req) {

        return ResponseEntity.ok(storeService.searchStores(req));
    }
}

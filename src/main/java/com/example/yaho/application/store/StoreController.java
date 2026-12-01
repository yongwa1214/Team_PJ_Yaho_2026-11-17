package com.example.yaho.application.store;

import com.example.yaho.application.store.model.GetStoreSearchReq;
import com.example.yaho.application.store.model.PostStoreReq;
import com.example.yaho.application.store.model.PostStoreEventReq;
import com.example.yaho.application.store.model.PatchStoreOpenReq;
import com.example.yaho.configuration.jwt.JwtUserDetails;
import com.example.yaho.configuration.enumCode.model.user.EnumUserRole;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/store")
@RequiredArgsConstructor
public class StoreController {

    private final StoreService storeService;

    // OWNER 권한 확인
    private boolean isOwner(JwtUserDetails jwtUserDetails) {
        return jwtUserDetails != null
                && jwtUserDetails.getRole() == EnumUserRole.OWNER;
    }

    // 음식점 등록
    @PostMapping("/info")
    public ResponseEntity<?> saveStore(
            @RequestBody PostStoreReq postStoreReq,
            @AuthenticationPrincipal JwtUserDetails jwtUserDetails) {

        if (jwtUserDetails == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        if (!isOwner(jwtUserDetails)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        storeService.saveStore(postStoreReq, jwtUserDetails.getUserId());
        return ResponseEntity.ok().build();
    }

    // 가게 정보 조회
    @GetMapping("/info")
    public ResponseEntity<?> getStoreInfo(
            @AuthenticationPrincipal JwtUserDetails jwtUserDetails) {

        if (jwtUserDetails == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        if (!isOwner(jwtUserDetails)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        return ResponseEntity.ok(
                storeService.getStoreInfo(jwtUserDetails.getUserId())
        );
    }

    // 가게 정보 수정
    @PutMapping("/info")
    public ResponseEntity<?> updateStoreInfo(
            @RequestBody PostStoreReq postStoreReq,
            @AuthenticationPrincipal JwtUserDetails jwtUserDetails) {

        if (jwtUserDetails == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        if (!isOwner(jwtUserDetails)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        storeService.updateStoreInfo(postStoreReq, jwtUserDetails.getUserId());
        return ResponseEntity.ok().build();
    }

    // 이벤트 등록
    @PostMapping("/event")
    public ResponseEntity<?> saveStoreEvent(
            @RequestBody PostStoreEventReq req,
            @AuthenticationPrincipal JwtUserDetails jwtUserDetails) {

        if (jwtUserDetails == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        if (!isOwner(jwtUserDetails)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        storeService.saveStoreEvent(req, jwtUserDetails.getUserId());
        return ResponseEntity.ok().build();
    }

    // 이벤트 수정
    @PutMapping("/event")
    public ResponseEntity<?> updateStoreEvent(
            @RequestBody PostStoreEventReq req,
            @AuthenticationPrincipal JwtUserDetails jwtUserDetails) {

        if (jwtUserDetails == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        if (!isOwner(jwtUserDetails)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        storeService.updateStoreEvent(req, jwtUserDetails.getUserId());
        return ResponseEntity.ok().build();
    }

    // 영업 상태 변경
    @PatchMapping("/event")
    public ResponseEntity<?> updateStoreOpen(
            @RequestBody PatchStoreOpenReq req,
            @AuthenticationPrincipal JwtUserDetails jwtUserDetails) {

        if (jwtUserDetails == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        if (!isOwner(jwtUserDetails)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        storeService.updateStoreOpen(req, jwtUserDetails.getUserId());
        return ResponseEntity.ok().build();
    }

    // 음식점 카테고리 조회 (공개)
    @GetMapping("/category")
    public ResponseEntity<?> getCategories() {
        return ResponseEntity.ok(storeService.getCategories());
    }

    // 음식점 검색 (공개)
    @GetMapping("/search")
    public ResponseEntity<?> searchStores(
            @ModelAttribute GetStoreSearchReq req) {
        return ResponseEntity.ok(storeService.searchStores(req));
    }
}
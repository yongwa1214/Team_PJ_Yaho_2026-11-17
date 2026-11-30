package com.example.yaho.application.store;

import com.example.yaho.application.store.model.GetStoreSearchReq;
import com.example.yaho.application.store.model.PostStoreReq;
import com.example.yaho.application.store.model.PostStoreEventReq;
import com.example.yaho.application.store.model.PatchStoreOpenReq;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/store")
@RequiredArgsConstructor
public class StoreController {

    private final StoreService storeService;

    // 음식점 등록
    // TODO: 로그인 인증 필요
    @PostMapping("/info")
    public ResponseEntity<?> saveStore(@RequestBody PostStoreReq postStoreReq) {
        storeService.saveStore(postStoreReq, 1L);
        return ResponseEntity.status(HttpStatus.OK).build();
    }

    // 가게 정보 조회
    // TODO: 로그인 인증 필요
    @GetMapping("/info")
    public ResponseEntity<?> getStoreInfo() {
        return ResponseEntity.ok(storeService.getStoreInfo(1L));
    }

    // 가게 정보 수정
    // TODO: 로그인 인증 필요
    @PutMapping("/info")
    public ResponseEntity<?> updateStoreInfo(
            @RequestBody PostStoreReq postStoreReq) {

        storeService.updateStoreInfo(postStoreReq, 1L);
        return ResponseEntity.ok().build();
    }

    // 이벤트 등록
    // TODO: 로그인 인증 필요
    @PostMapping("/event")
    public ResponseEntity<?> saveStoreEvent(
            @RequestBody PostStoreEventReq req) {

        storeService.saveStoreEvent(req, 1L);
        return ResponseEntity.ok().build();
    }

    // 이벤트 수정
    // TODO: 로그인 인증 필요
    @PutMapping("/event")
    public ResponseEntity<?> updateStoreEvent(
            @RequestBody PostStoreEventReq req) {

        storeService.updateStoreEvent(req, 1L);
        return ResponseEntity.ok().build();
    }

    // 가게 영업 상태 변경 (ON/OFF)
    // TODO: 로그인 인증 필요
    @PatchMapping("/event")
    public ResponseEntity<?> updateStoreOpen(
            @RequestBody PatchStoreOpenReq req) {

        storeService.updateStoreOpen(req, 1L);
        return ResponseEntity.ok().build();
    }

    // 음식점 카테고리 조회
    @GetMapping("/category")
    public ResponseEntity<?> getCategories() {
        return ResponseEntity.ok(storeService.getCategories());
    }

    // 음식점 검색
    @GetMapping("/search")
    public ResponseEntity<?> searchStores(
            @ModelAttribute GetStoreSearchReq req) {

        return ResponseEntity.ok(storeService.searchStores(req));
    }
}
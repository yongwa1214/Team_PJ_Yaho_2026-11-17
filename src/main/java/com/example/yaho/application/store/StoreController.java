package com.example.yaho.application.store;

import com.example.yaho.application.store.model.PostStoreReq;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Repository;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/store")
@RequiredArgsConstructor
public class StoreController {
    private final StoreService storeService;

    @PostMapping("/info")
    public ResponseEntity<?> saveStore (@RequestBody PostStoreReq postStoreReq) {
        storeService.saveStore(postStoreReq,1L);
        return ResponseEntity.status(HttpStatus.OK).build();
    }
}

package com.example.yaho.application.menu;

import com.example.yaho.application.menu.model.MenuManageRequest;
import com.example.yaho.application.menu.model.MenuCategoryRequest;
import com.example.yaho.application.menu.model.MenuOptionsResponse;
import com.example.yaho.application.menu.model.StoreMenusResponse;
import com.example.yaho.configuration.jwt.JwtUserDetails;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequiredArgsConstructor
public class MenuController {

    private final MenuService menuService;

    // 메뉴 카테고리 등록 (사장님 전용)
    @PostMapping("/owner/menu/category")
    public ResponseEntity<Void> createMenuCategory(
            @RequestBody @Valid MenuCategoryRequest request,
            @AuthenticationPrincipal JwtUserDetails jwtUserDetails) {

        if (jwtUserDetails == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        menuService.createMenuCategory(request, jwtUserDetails);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    // 가게 메뉴 조회 (일반 사용자)
    @GetMapping("/store/{storeId}/menus")
    public ResponseEntity<StoreMenusResponse> getUserStoreMenus(
            @PathVariable Long storeId) {

        return ResponseEntity.ok(menuService.getUserStoreMenus(storeId));
    }

    // 메뉴 옵션 조회 (일반 사용자)
    @GetMapping("/menu/{menuId}/options")
    public ResponseEntity<MenuOptionsResponse> getUserMenuOptions(
            @PathVariable Long menuId) {

        return ResponseEntity.ok(menuService.getUserMenuOptions(menuId));
    }

    // 가게 메뉴 조회 (사장님)
    @GetMapping("/owner/store/{storeId}/menus")
    public ResponseEntity<StoreMenusResponse> getOwnerStoreMenus(
            @PathVariable Long storeId,
            @AuthenticationPrincipal JwtUserDetails jwtUserDetails) {

        if (jwtUserDetails == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        return ResponseEntity.ok(
                menuService.getOwnerStoreMenus(storeId, jwtUserDetails)
        );
    }

    // 메뉴 옵션 조회 (사장님)
    @GetMapping("/owner/menu/{menuId}/options")
    public ResponseEntity<MenuOptionsResponse> getOwnerMenuOptions(
            @PathVariable Long menuId,
            @AuthenticationPrincipal JwtUserDetails jwtUserDetails) {

        if (jwtUserDetails == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        return ResponseEntity.ok(
                menuService.getOwnerMenuOptions(menuId, jwtUserDetails)
        );
    }

    // 메뉴 등록 (사장님)
    @PostMapping("/menu/owner")
    public ResponseEntity<Void> createMenu(
            @RequestPart(required = false) MultipartFile img,
            @RequestPart("request") @Valid MenuManageRequest request,
            @AuthenticationPrincipal JwtUserDetails jwtUserDetails) {

        if (jwtUserDetails == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        menuService.createMenu(img, request, jwtUserDetails);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    // 메뉴 수정 (사장님)
    @PutMapping("/menu/owner")
    public ResponseEntity<Void> updateMenu(
            @RequestPart(required = false) MultipartFile img,
            @RequestPart @Valid MenuManageRequest request,
            @AuthenticationPrincipal JwtUserDetails jwtUserDetails) {

        if (jwtUserDetails == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        menuService.updateMenu(img, request, jwtUserDetails);
        return ResponseEntity.ok().build();
    }
}
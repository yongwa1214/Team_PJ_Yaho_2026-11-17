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

    @PostMapping("/owner/menu/category")
    public ResponseEntity<Void> createMenuCategory(
            @RequestBody @Valid MenuCategoryRequest request,
            @AuthenticationPrincipal JwtUserDetails jwtUserDetails) {
        menuService.createMenuCategory(request, jwtUserDetails);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @GetMapping("/store/{storeId}/menus")
    public ResponseEntity<StoreMenusResponse> getUserStoreMenus(@PathVariable Long storeId) {
        return ResponseEntity.ok(menuService.getUserStoreMenus(storeId));
    }

    @GetMapping("/menu/{menuId}/options")
    public ResponseEntity<MenuOptionsResponse> getUserMenuOptions(@PathVariable Long menuId) {
        return ResponseEntity.ok(menuService.getUserMenuOptions(menuId));
    }

    @GetMapping("/owner/store/{storeId}/menus")
    public ResponseEntity<StoreMenusResponse> getOwnerStoreMenus(
            @PathVariable Long storeId,
            @AuthenticationPrincipal JwtUserDetails jwtUserDetails) {
        return ResponseEntity.ok(menuService.getOwnerStoreMenus(storeId, jwtUserDetails));
    }

    @GetMapping("/owner/menu/{menuId}/options")
    public ResponseEntity<MenuOptionsResponse> getOwnerMenuOptions(
            @PathVariable Long menuId,
            @AuthenticationPrincipal JwtUserDetails jwtUserDetails) {
        return ResponseEntity.ok(menuService.getOwnerMenuOptions(menuId, jwtUserDetails));
    }

    @PostMapping("/menu/owner")
    public ResponseEntity<Void> createMenu(@RequestPart(required = false) MultipartFile img,
                                           @RequestPart("request") @Valid MenuManageRequest request,
                                           @AuthenticationPrincipal JwtUserDetails jwtUserDetails) {
        menuService.createMenu(img, request, jwtUserDetails);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @PutMapping("/menu/owner")
    public ResponseEntity<Void> updateMenu(
                                           @RequestPart(required = false) MultipartFile img,
                                           @RequestPart @Valid MenuManageRequest request,
                                           @AuthenticationPrincipal JwtUserDetails jwtUserDetails) {
        menuService.updateMenu( img, request, jwtUserDetails);
        return ResponseEntity.ok().build();
    }
}

package com.example.yaho.application.menu;

import com.example.yaho.application.menu.model.MenuManageRequest;
import com.example.yaho.application.menu.model.MenuCategoryRequest;
import com.example.yaho.application.menu.model.MenuOptionsResponse;
import com.example.yaho.application.menu.model.MenuOptionsCreateRequest;
import com.example.yaho.application.menu.model.StoreMenusResponse;
import com.example.yaho.configuration.jwt.JwtUserDetails;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.validation.annotation.Validated;

import java.util.List;

@RestController
@RequiredArgsConstructor
@Validated
public class MenuController {

    private final MenuService menuService;

    // GET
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

    // POST 메뉴
    //카테고리 생성
    @PostMapping("/owner/menu/category")
    public ResponseEntity<?> createMenuCategory(
            @RequestBody @Valid MenuCategoryRequest request,
            @AuthenticationPrincipal JwtUserDetails jwtUserDetails) {
        menuService.createMenuCategory(request, jwtUserDetails);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    //메뉴 생성, 메뉴와 옵션을 동시에 등록할 수 있음
    @PostMapping("/menu/owner")
    public ResponseEntity<?> createMenu(
                                           @RequestPart(required = false) MultipartFile img,
                                           @RequestPart @Valid MenuManageRequest request,
                                           @AuthenticationPrincipal JwtUserDetails jwtUserDetails) {
        menuService.createMenu(img, request, jwtUserDetails);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @PostMapping("/owner/menu/options")
    public ResponseEntity<?> createMenuOptions(
            @RequestParam Long menuId,
            @RequestBody @NotEmpty List<@Valid MenuOptionsCreateRequest> request,
            @AuthenticationPrincipal JwtUserDetails jwtUserDetails) {
        menuService.createMenuOptions(menuId, request, jwtUserDetails);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    // PUT
    @PutMapping("/menu/owner")
    public ResponseEntity<?> updateMenu(
                                           @RequestPart(required = false) MultipartFile img,
                                           @RequestPart @Valid MenuManageRequest request,
                                           @AuthenticationPrincipal JwtUserDetails jwtUserDetails) {
        menuService.updateMenu( img, request, jwtUserDetails);
        return ResponseEntity.ok().build();
    }


    // DELETE
}

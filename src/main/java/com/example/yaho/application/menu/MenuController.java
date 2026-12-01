package com.example.yaho.application.menu;

import com.example.yaho.application.menu.model.menu.MenuCreateRequest;
import com.example.yaho.application.menu.model.menu.MenuUpdateRequest;
import com.example.yaho.application.menu.model.menu.MenuStatusUpdateRequest;
import com.example.yaho.application.menu.model.category.MenuCategoryItemRequest;
import com.example.yaho.application.menu.model.category.MenuCategoryGetRes;
import com.example.yaho.application.menu.model.category.MenuCategoryUpdateRequest;
import com.example.yaho.application.menu.model.category.MenuCategoryOrderRequest;
import com.example.yaho.application.menu.model.option.MenuOptionsResponse;
import com.example.yaho.application.menu.model.option.MenuOptionsBatchCreateRequest;
import com.example.yaho.application.menu.model.option.MenuOptionPutReq;
import com.example.yaho.application.menu.model.menu.StoreMenusResponse;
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
    // 카테고리 조회
    @GetMapping("/store/{storeId}/categories")
    public ResponseEntity<List<MenuCategoryGetRes>> getUserStoreCategories(@PathVariable Long storeId) {
        return ResponseEntity.ok(menuService.getUserStoreCategories(storeId));
    }

    // 유저 메뉴 목록 조회
    @GetMapping("/store/{storeId}/menus")
    public ResponseEntity<StoreMenusResponse> getUserStoreMenus(@PathVariable Long storeId) {
        return ResponseEntity.ok(menuService.getUserStoreMenus(storeId));
    }

    // 유저 옵션 조회(메뉴도 다시 한 번 조회)
    @GetMapping("/menu/{menuId}/options")
    public ResponseEntity<MenuOptionsResponse> getUserMenuOptions(@PathVariable Long menuId) {
        return ResponseEntity.ok(menuService.getUserMenuOptions(menuId));
    }

    // 사장 가게 메뉴 조회
    @GetMapping("/owner/store/{storeId}/menus")
    public ResponseEntity<StoreMenusResponse> getOwnerStoreMenus(
            @PathVariable Long storeId,
            @AuthenticationPrincipal JwtUserDetails jwtUserDetails) {
        return ResponseEntity.ok(menuService.getOwnerStoreMenus(storeId, jwtUserDetails));
    }

    // 사장 가게 옵션 조회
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
            @RequestBody @Valid MenuCategoryItemRequest request,
            @AuthenticationPrincipal JwtUserDetails jwtUserDetails) {
        menuService.createMenuCategory(request, jwtUserDetails);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    //메뉴 생성, 메뉴와 옵션을 동시에 등록할 수 있음
    @PostMapping("/owner/menu")
    public ResponseEntity<?> createMenu(
                                           @RequestPart(required = false) MultipartFile img,
                                           @RequestPart @Valid MenuCreateRequest request,
                                           @AuthenticationPrincipal JwtUserDetails jwtUserDetails) {
        menuService.createMenu(img, request, jwtUserDetails);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    // 단건 옵션 생성 (parents - child, child)
    @PostMapping("/owner/menu/options")
    public ResponseEntity<?> createMenuOptions(
            @RequestBody @Valid MenuOptionsBatchCreateRequest request,
            @AuthenticationPrincipal JwtUserDetails jwtUserDetails) {
        menuService.createMenuOptions(request.menuId(), request.options(), jwtUserDetails);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    // PUT
    //메뉴 수정
    @PutMapping("/menu/owner")
    public ResponseEntity<?> updateMenu(
                                           @RequestPart(required = false) MultipartFile img,
                                           @RequestPart @Valid MenuUpdateRequest request,
                                           @AuthenticationPrincipal JwtUserDetails jwtUserDetails) {
        menuService.updateMenu( img, request, jwtUserDetails);
        return ResponseEntity.ok().build();
    }

    // 카테고리 수정
    @PatchMapping("/owner/menu/category")
    public ResponseEntity<?> updateMenuCategory(
            @RequestBody @Valid MenuCategoryUpdateRequest request,
            @AuthenticationPrincipal JwtUserDetails jwtUserDetails) {
        menuService.updateMenuCategory(request, jwtUserDetails);
        return ResponseEntity.ok().build();
    }

    //옵션 수정
    @PutMapping("/owner/menu/option")
    public ResponseEntity<?> updateMenuOption(
            @RequestBody @Valid MenuOptionPutReq request,
            @AuthenticationPrincipal JwtUserDetails jwtUserDetails) {
        menuService.updateMenuOption(request, jwtUserDetails);
        return ResponseEntity.ok().build();
    }

    @PatchMapping("/owner/menu/categories/order")
    public ResponseEntity<?> updateMenuCategoryOrder(
            @RequestBody @NotEmpty List<@Valid MenuCategoryOrderRequest> request,
            @AuthenticationPrincipal JwtUserDetails jwtUserDetails) {
        menuService.updateMenuCategoryOrder(request, jwtUserDetails);
        return ResponseEntity.ok().build();
    }

    @PatchMapping("/owner/menu/status")
    public ResponseEntity<?> updateMenuStatus(
            @RequestBody @Valid MenuStatusUpdateRequest request,
            @AuthenticationPrincipal JwtUserDetails jwtUserDetails) {
        menuService.updateMenuStatus(request, jwtUserDetails);
        return ResponseEntity.ok().build();
    }


    // DELETE
}

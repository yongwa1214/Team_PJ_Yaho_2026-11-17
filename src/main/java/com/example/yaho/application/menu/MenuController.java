package com.example.yaho.application.menu;

import com.example.yaho.application.menu.model.menu.MenuPostReq;
import com.example.yaho.application.menu.model.menu.MenuPutReq;
import com.example.yaho.application.menu.model.menu.MenuStatusPatchReq;
import com.example.yaho.application.menu.model.category.MenuCategoryPostReq;
import com.example.yaho.application.menu.model.category.MenuCategoryPatchReq;
import com.example.yaho.application.menu.model.category.MenuCategoryOrderPatchReq;
import com.example.yaho.application.menu.model.option.MenuOptionGetRes;
import com.example.yaho.application.menu.model.option.MenuOptionBatchPostReq;
import com.example.yaho.application.menu.model.option.MenuOptionPutReq;
import com.example.yaho.application.menu.model.menu.MenuGetRes;
import com.example.yaho.application.menu.model.menu.MenuRecommendationGetRes;
import com.example.yaho.configuration.jwt.JwtUserDetails;
import com.example.yaho.swagger.docs.MenuDocs;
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
public class MenuController implements MenuDocs {

    private final MenuService menuService;

    // GET
    // 유저 메뉴 목록 조회
    @GetMapping("/store/{storeId}/menus")
    public ResponseEntity<MenuGetRes> getUserStoreMenus(@PathVariable Long storeId) {
        return ResponseEntity.ok(menuService.getUserStoreMenus(storeId));
    }

    // 장바구니 추천 메뉴 조회 (가게의 사이드, 음료)
    @GetMapping("/store/{storeId}/menus/recommendations")
    public ResponseEntity<MenuRecommendationGetRes> getStoreRecommendationMenus(@PathVariable Long storeId) {
        return ResponseEntity.ok(menuService.getStoreRecommendationMenus(storeId));
    }

    // 유저 옵션 조회(메뉴도 다시 한 번 조회)
    @GetMapping("/menu/{menuId}/options")
    public ResponseEntity<MenuOptionGetRes> getUserMenuOptions(@PathVariable Long menuId) {
        return ResponseEntity.ok(menuService.getUserMenuOptions(menuId));
    }

    // 사장 가게 메뉴 조회
    @GetMapping("/owner/store/{storeId}/menus")
    public ResponseEntity<MenuGetRes> getOwnerStoreMenus(
            @PathVariable Long storeId,
            @AuthenticationPrincipal JwtUserDetails jwtUserDetails) {
        return ResponseEntity.ok(menuService.getOwnerStoreMenus(storeId, jwtUserDetails));
    }

    // 사장 가게 옵션 조회
    @GetMapping("/owner/menu/{menuId}/options")
    public ResponseEntity<MenuOptionGetRes> getOwnerMenuOptions(
            @PathVariable Long menuId,
            @AuthenticationPrincipal JwtUserDetails jwtUserDetails) {
        return ResponseEntity.ok(menuService.getOwnerMenuOptions(menuId, jwtUserDetails));
    }

    // POST 메뉴
    //카테고리 생성
    @PostMapping("/owner/menu/category")
    public ResponseEntity<?> createMenuCategory(
            @RequestBody @Valid MenuCategoryPostReq request,
            @AuthenticationPrincipal JwtUserDetails jwtUserDetails) {
        menuService.createMenuCategory(request, jwtUserDetails);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    //메뉴 생성, 메뉴와 옵션을 동시에 등록할 수 있음
    @PostMapping("/owner/menu")
    public ResponseEntity<?> createMenu(
                                           @RequestPart(required = false) MultipartFile img,
                                           @RequestPart @Valid MenuPostReq request,
                                           @AuthenticationPrincipal JwtUserDetails jwtUserDetails) {
        menuService.createMenu(img, request, jwtUserDetails);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    // 단건 옵션 생성 (parents - child, child)
    @PostMapping("/owner/menu/options")
    public ResponseEntity<?> createMenuOptions(
            @RequestBody @Valid MenuOptionBatchPostReq request,
            @AuthenticationPrincipal JwtUserDetails jwtUserDetails) {
        menuService.createMenuOptions(request.menuId(), request.options(), jwtUserDetails);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    // 메뉴 복사 (옵션·이미지 포함, 숨김 상태로 생성)
    @PostMapping("/owner/menu/{menuId}/copy")
    public ResponseEntity<?> copyMenu(
            @PathVariable Long menuId,
            @AuthenticationPrincipal JwtUserDetails jwtUserDetails) {
        menuService.copyMenu(menuId, jwtUserDetails);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    // PUT
    //메뉴 수정
    @PutMapping("/menu/owner")
    public ResponseEntity<?> updateMenu(
                                           @RequestPart(required = false) MultipartFile img,
                                           @RequestPart @Valid MenuPutReq request,
                                           @AuthenticationPrincipal JwtUserDetails jwtUserDetails) {
        menuService.updateMenu( img, request, jwtUserDetails);
        return ResponseEntity.ok().build();
    }

    // 카테고리 수정
    @PatchMapping("/owner/menu/category")
    public ResponseEntity<?> updateMenuCategory(
            @RequestBody @Valid MenuCategoryPatchReq request,
            @AuthenticationPrincipal JwtUserDetails jwtUserDetails) {
        menuService.updateMenuCategory(request, jwtUserDetails);
        return ResponseEntity.ok().build();
    }

    //옵션 수정
    @PutMapping("/owner/menu/options/{moId}")
    public ResponseEntity<?> updateMenuOption(
            @PathVariable Long moId,
            @RequestBody @Valid MenuOptionPutReq request,
            @AuthenticationPrincipal JwtUserDetails jwtUserDetails) {
        menuService.updateMenuOption(moId, request, jwtUserDetails);
        return ResponseEntity.ok().build();
    }

    @PatchMapping("/owner/menu/categories/order")
    public ResponseEntity<?> updateMenuCategoryOrder(
            @RequestBody @NotEmpty List<@Valid MenuCategoryOrderPatchReq> request,
            @AuthenticationPrincipal JwtUserDetails jwtUserDetails) {
        menuService.updateMenuCategoryOrder(request, jwtUserDetails);
        return ResponseEntity.ok().build();
    }

    @PatchMapping("/owner/menu/status")
    public ResponseEntity<?> updateMenuStatus(
            @RequestBody @Valid MenuStatusPatchReq request,
            @AuthenticationPrincipal JwtUserDetails jwtUserDetails) {
        menuService.updateMenuStatus(request, jwtUserDetails);
        return ResponseEntity.ok().build();
    }


    // DELETE
    // 카테고리 삭제 (메뉴가 있으면 삭제 불가), 예: DELETE /owner/menu/categories?ids=1,2,3
    @DeleteMapping("/owner/menu/categories")
    public ResponseEntity<?> deleteMenuCategories(
            @RequestParam List<Long> ids,
            @AuthenticationPrincipal JwtUserDetails jwtUserDetails) {
        menuService.deleteMenuCategories(ids, jwtUserDetails);
        return ResponseEntity.ok().build();
    }

    // 메뉴 삭제 (하위 옵션도 함께 삭제), 예: DELETE /owner/menus?ids=1,2,3
    @DeleteMapping("/owner/menus")
    public ResponseEntity<?> deleteMenus(
            @RequestParam List<Long> ids,
            @AuthenticationPrincipal JwtUserDetails jwtUserDetails) {
        menuService.deleteMenus(ids, jwtUserDetails);
        return ResponseEntity.ok().build();
    }

    // 옵션 삭제 (parent 삭제 시 child도 함께 삭제), 예: DELETE /owner/menu/{menuId}/options?ids=1,2
    @DeleteMapping("/owner/menu/{menuId}/options")
    public ResponseEntity<?> deleteMenuOptions(
            @PathVariable Long menuId,
            @RequestParam List<Long> ids,
            @AuthenticationPrincipal JwtUserDetails jwtUserDetails) {
        menuService.deleteMenuOptions(menuId, ids, jwtUserDetails);
        return ResponseEntity.ok().build();
    }
}

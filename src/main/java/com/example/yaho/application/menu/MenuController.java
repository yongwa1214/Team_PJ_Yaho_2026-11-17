package com.example.yaho.application.menu;

import com.example.yaho.application.menu.model.MenuOptionsResponse;
import com.example.yaho.application.menu.model.StoreMenusResponse;
import com.example.yaho.configuration.jwt.JwtUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class MenuController {

    private final MenuService menuService;

    @GetMapping("/store/{storeId}/menus")
    public ResponseEntity<StoreMenusResponse> getStoreMenus(@PathVariable Long storeId
                                , @AuthenticationPrincipal JwtUserDetails jwtUserDetails) {
        return ResponseEntity.ok(menuService.getStoreMenus(storeId, jwtUserDetails.getRole()));
    }

    @GetMapping("/menu/{menuId}/options")
    public ResponseEntity<MenuOptionsResponse> getMenuOptions(@PathVariable Long menuId,
                                                               @AuthenticationPrincipal JwtUserDetails jwtUserDetails) {
        return ResponseEntity.ok(menuService.getMenuOptions(menuId, jwtUserDetails.getRole()));
    }
}

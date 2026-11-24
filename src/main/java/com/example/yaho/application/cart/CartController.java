package com.example.yaho.application.cart;

import com.example.yaho.application.cart.model.CartGetRes;
import com.example.yaho.application.cart.model.CartPostReq;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    @PostMapping
    public ResponseEntity<?> saveCart(@RequestBody CartPostReq cartPostReq) {
        cartService.saveCart(cartPostReq, getLoginUserId());
        return ResponseEntity.ok().build();
    }

    @GetMapping
    public ResponseEntity<?> findCart() {
        List<CartGetRes> result = cartService.findCart(getLoginUserId());
        return ResponseEntity.ok(result);
    }

    private Long getLoginUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getPrincipal())) {
            throw new IllegalStateException("로그인이 필요합니다.");
        }

        return Long.valueOf(authentication.getPrincipal().toString());
    }

    @PutMapping
    public ResponseEntity<?> updateCart(
            @RequestParam Long cartId,
            @RequestParam Integer quantity
    ) {
        cartService.updateCart(cartId, quantity, getLoginUserId());
        return ResponseEntity.ok().build();
    }

    @DeleteMapping
    public ResponseEntity<?> deleteCart() {
        cartService.deleteAllCart(getLoginUserId());
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{cartId}")
    public ResponseEntity<?> deleteCart(@PathVariable Long cartId) {
        cartService.deleteCart(cartId, getLoginUserId());
        return ResponseEntity.ok().build();
    }
}

package com.example.yaho.application.cart;

import com.example.yaho.application.cart.model.CartGetRes;
import com.example.yaho.application.cart.model.CartPostReq;
import com.example.yaho.application.cart.model.CartPutReq;
import com.example.yaho.configuration.jwt.JwtUserDetails;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    // 장바구니 등록 (로그인 필수)
    @PostMapping
    public ResponseEntity<?> saveCart(
            @RequestBody @Valid CartPostReq cartPostReq,
            @AuthenticationPrincipal JwtUserDetails jwtUserDetails) {

        if (jwtUserDetails == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        cartService.saveCart(cartPostReq, jwtUserDetails);
        return ResponseEntity.ok().build();
    }

    // 장바구니 조회 (로그인 필수)
    @GetMapping
    public ResponseEntity<?> findCart(
            @AuthenticationPrincipal JwtUserDetails jwtUserDetails) {

        if (jwtUserDetails == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        List<CartGetRes> result = cartService.findCart(jwtUserDetails);
        return ResponseEntity.ok(result);
    }

    // 장바구니 수정 (로그인 필수)
    @PutMapping
    public ResponseEntity<?> updateCart(
            @RequestBody @Valid CartPutReq cartPutReq,
            @AuthenticationPrincipal JwtUserDetails jwtUserDetails) {

        if (jwtUserDetails == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        cartService.updateCart(cartPutReq, jwtUserDetails.getUserId());
        return ResponseEntity.ok().build();
    }

    // 장바구니 전체 삭제 (로그인 필수)
    @DeleteMapping
    public ResponseEntity<?> deleteCart(
            @AuthenticationPrincipal JwtUserDetails jwtUserDetails) {

        if (jwtUserDetails == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        cartService.deleteAllCart(jwtUserDetails.getUserId());
        return ResponseEntity.ok().build();
    }

    // 장바구니 개별 삭제 (로그인 필수)
    @DeleteMapping("/{cartId}")
    public ResponseEntity<?> deleteCart(
            @PathVariable Long cartId,
            @AuthenticationPrincipal JwtUserDetails jwtUserDetails) {

        if (jwtUserDetails == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        cartService.deleteCart(cartId, jwtUserDetails.getUserId());
        return ResponseEntity.ok().build();
    }
}
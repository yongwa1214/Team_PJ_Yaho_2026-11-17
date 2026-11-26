package com.example.yaho.application.cart;

import com.example.yaho.application.cart.model.CartGetRes;
import com.example.yaho.application.cart.model.CartPostReq;
import jakarta.validation.Valid;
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
    public ResponseEntity<?> saveCart(@RequestBody @Valid CartPostReq cartPostReq) {
        cartService.saveCart(cartPostReq, 1L);
        return ResponseEntity.ok().build();
    }

    @GetMapping
    public ResponseEntity<?> findCart() {
        List<CartGetRes> result = cartService.findCart(1L);
        return ResponseEntity.ok(result);
    }


    @PutMapping
    public ResponseEntity<?> updateCart(
            @RequestParam Long cartId,
            @RequestParam Integer quantity
    ) {
        cartService.updateCart(cartId, quantity, 1L);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping
    public ResponseEntity<?> deleteCart() {
        cartService.deleteAllCart(1L);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{cartId}")
    public ResponseEntity<?> deleteCart(@PathVariable Long cartId) {
        cartService.deleteCart(cartId, 1L);
        return ResponseEntity.ok().build();
    }
}

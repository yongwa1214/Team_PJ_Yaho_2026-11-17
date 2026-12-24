package com.example.yaho.application.cart;

import com.example.yaho.application.cart.model.CartGetRes;
import com.example.yaho.application.cart.model.CartPostReq;
import com.example.yaho.application.cart.model.CartPutReq;
import com.example.yaho.configuration.exception.BusinessException;
import com.example.yaho.configuration.exception.ErrorCode;
import com.example.yaho.configuration.jwt.JwtUserDetails;
import com.example.yaho.swagger.docs.CartDocs;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/cart")
@RequiredArgsConstructor
public class CartController implements CartDocs {

    private final CartService cartService;

    @PostMapping
    public ResponseEntity<?> saveCart(@RequestBody @Valid CartPostReq cartPostReq
                                    , @AuthenticationPrincipal JwtUserDetails jwtUserDetails) {
        if (jwtUserDetails == null) {
            throw new BusinessException(ErrorCode.LOGIN_REQUIRED);
        }
        cartService.saveCart(cartPostReq, jwtUserDetails);
        return ResponseEntity.ok().build();
    }

    @GetMapping
    public ResponseEntity<?> findCart(@AuthenticationPrincipal JwtUserDetails jwtUserDetails) {
        if (jwtUserDetails == null) {
            throw new BusinessException(ErrorCode.LOGIN_REQUIRED);
        }
        List<CartGetRes> result = cartService.findCart(jwtUserDetails);
        return ResponseEntity.ok(result);
    }


    @PutMapping
    public ResponseEntity<?> updateCart(@RequestBody @Valid CartPutReq cartPutReq
                                      , @AuthenticationPrincipal JwtUserDetails jwtUserDetails) {
        if (jwtUserDetails == null) {
            throw new BusinessException(ErrorCode.LOGIN_REQUIRED);
        }
        cartService.updateCart(cartPutReq, jwtUserDetails.getUserId());
        return ResponseEntity.ok().build();
    }

    @DeleteMapping
    public ResponseEntity<?> deleteCart(@AuthenticationPrincipal JwtUserDetails jwtUserDetails) {
        if (jwtUserDetails == null) {
            throw new BusinessException(ErrorCode.LOGIN_REQUIRED);
        }
        cartService.deleteAllCart(jwtUserDetails.getUserId());
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{cartId}")
    public ResponseEntity<?> deleteCart(@PathVariable Long cartId
                                      , @AuthenticationPrincipal JwtUserDetails jwtUserDetails) {
        if (jwtUserDetails == null) {
            throw new BusinessException(ErrorCode.LOGIN_REQUIRED);
        }
        cartService.deleteCart(cartId, jwtUserDetails.getUserId());
        return ResponseEntity.ok().build();
    }
}

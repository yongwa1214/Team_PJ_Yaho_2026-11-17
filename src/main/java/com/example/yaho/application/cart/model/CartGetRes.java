package com.example.yaho.application.cart.model;

import com.example.yaho.configuration.enumCode.model.menu.EnumMenuStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Builder
public class CartGetRes {
    private Long cartId;
    private Long storeId;
    private String storeName;
    private Integer deliveryFee;
    private Integer packingFee;
    private Integer minOrderPrice;
    private Long menuId;
    private String menuName;
    private String menuImage;
    private Integer price;
    private Integer quantity;
    private EnumMenuStatus status; // 품절 표시용. JSON에는 "판매중", "품절"처럼 내려간다.
    private List<CartOptionDto> options;
}

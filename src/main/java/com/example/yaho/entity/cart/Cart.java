package com.example.yaho.entity.cart;

import com.example.yaho.entity.UpdatedAt;
import com.example.yaho.entity.menu.Menu;
import com.example.yaho.entity.store.Store;
import com.example.yaho.entity.user.Users;
import jakarta.persistence.*;
import lombok.*;



@Entity
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class Cart extends UpdatedAt {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long cartId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private Users user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "store_id", nullable = false)
    private Store store;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "menu_id", nullable = false)
    private Menu menu;

    @Builder.Default
    private Integer quantity = 1;


    public void updateQuantity (Integer quantity) {
        this.quantity = quantity;
    }

}


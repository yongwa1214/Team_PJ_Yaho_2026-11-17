package com.example.yaho.entity.cart;

import com.example.yaho.entity.UpdatedAt;
import com.example.yaho.entity.menu.Menu;
import com.example.yaho.entity.menu.MenuOption;
import com.example.yaho.entity.store.Store;
import com.example.yaho.entity.user.Users;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;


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

    @Column(nullable = false)
    private Integer quantity;


    @OneToMany(mappedBy = "cart", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<CartOption> options = new ArrayList<>();

    public void changeQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    // 기존 옵션은 orphanRemoval로 삭제된다.
    public void changeOptions(List<MenuOption> menuOptions) {
        this.options.clear();
        menuOptions.forEach(menuOption -> this.options.add(CartOption.builder()
                .cart(this)
                .menuOption(menuOption)
                .build()));
    }

}


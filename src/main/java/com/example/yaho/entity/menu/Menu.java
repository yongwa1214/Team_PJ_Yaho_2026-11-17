package com.example.yaho.entity.menu;

import com.example.yaho.entity.store.Store;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;

@Entity
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Menu {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long menuId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "mc_id", nullable = false)
    private MenuCategory menuCategory;

    @Column(length = 100, nullable = false)
    private String menuName;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String menuDescription;

    @Column(nullable = false)
    private Integer price;

    @Column(length = 500)
    private String menuImage;

    @Builder.Default
    @Column(nullable = false)
    private boolean soldOut = false;

    @Builder.Default
    @Column(nullable = false)
    private boolean isHide = false;

    @Column(nullable = false)
    private Integer taxPrice;

    public void changeSoldOut(boolean soldOut) {
        this.soldOut = soldOut;
    }

    public void changeHide(boolean hide) {
        this.isHide = hide;
    }

}

package com.example.yaho.entity.menu;

import com.example.yaho.configuration.enumCode.model.menu.EnumMenuCategoryTag;
import com.example.yaho.entity.store.Store;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
public class MenuCategory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long mcId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(nullable = false, name = "store_id")
    private Store store;

    @Column(nullable = false)
    private String categoryName;

    private Integer sortOrder;

    // 카테고리 분류(메인, 사이드, 음료). 지정하지 않으면 null
    @Column(length = 10)
    private EnumMenuCategoryTag mcTag;

    public void changeCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public void changeMcTag(EnumMenuCategoryTag mcTag) {
        this.mcTag = mcTag;
    }

    public void changeSortOrder(Integer sortOrder) {
        this.sortOrder = sortOrder;
    }


}

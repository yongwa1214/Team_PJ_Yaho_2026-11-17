package com.example.yaho.entity.menu;

import com.example.yaho.configuration.enumCode.model.menu.EnumMenuStatus;
import com.example.yaho.entity.store.Store;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.ColumnDefault;

@Entity
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Menu {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long menuId;

    // 메뉴의 소유 가게. 카테고리가 삭제되어도 가게 소속은 유지된다.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "store_id")
    private Store store;

    // 카테고리 삭제 시 연결이 끊어지므로 null 허용
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "mc_id")
    private MenuCategory menuCategory;

    @Column(length = 100, nullable = false)
    private String menuName;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String menuDescription;

    @Column(nullable = false)
    private Integer price;

    @Column(length = 500)
    private String menuImage;

    // EnumMenuStatus.CodeConverter(autoApply)로 소문자 code가 저장된다.
    @Builder.Default
    @Column(nullable = false, length = 20)
    @ColumnDefault("'on_sale'")
    private EnumMenuStatus status = EnumMenuStatus.ON_SALE;

    @Column(nullable = false)
    private Integer taxPrice;

    // 인기메뉴 여부. 기존 행에도 컬럼이 추가되도록 DB 기본값을 둔다.
    @Builder.Default
    @Column(nullable = false)
    @ColumnDefault("false")
    private boolean hotMenu = false;

    public void update(MenuCategory menuCategory, String menuName, String menuDescription,
                       Integer price, Integer taxPrice, EnumMenuStatus status, boolean hotMenu) {
        this.hotMenu = hotMenu;
        this.menuCategory = menuCategory;
        this.menuName = menuName;
        this.menuDescription = menuDescription;
        this.price = price;
        this.taxPrice = taxPrice;
        this.status = status;
    }

    public void changeImage(String menuImage) {
        this.menuImage = menuImage;
    }

    public void putOnSale() {
        this.status = EnumMenuStatus.ON_SALE;
    }

    public void soldOut() {
        this.status = EnumMenuStatus.SOLD_OUT;
    }

    public void hide() {
        this.status = EnumMenuStatus.HIDDEN;
    }

    // soft delete: 상태만 변경하고 업로드 이미지는 삭제되므로 이미지 정보도 비운다.
    public void delete() {
        this.status = EnumMenuStatus.DELETED;
        this.menuImage = null;
    }

    public boolean isDeleted() {
        return EnumMenuStatus.DELETED.equals(this.status);
    }

    public void detachCategory() {
        this.menuCategory = null;
    }
}

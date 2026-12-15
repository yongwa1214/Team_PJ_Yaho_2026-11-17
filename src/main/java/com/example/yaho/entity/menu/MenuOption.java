package com.example.yaho.entity.menu;

import com.example.yaho.configuration.enumCode.model.menu.EnumMenuStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.Comment;

import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class MenuOption {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long moId;

    @Column(nullable = false)
    private Long menuId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_id")
    private MenuOption parent;

//    @OneToMany(mappedBy = "parent")
//    @Builder.Default
//    private List<MenuOption> children = new ArrayList<>();

    @Column(nullable = false)
    @Builder.Default
    private Boolean isRequired = false;

    @Column(length = 100, nullable = false)
    private String optionName;

    @Column(nullable = false)
    private Integer optionPrice;

    @Column(nullable = false)
    private Integer taxPrice;

    @Builder.Default
    @Column(nullable = false, length = 20)
    @ColumnDefault("'on_sale'")
    private EnumMenuStatus status = EnumMenuStatus.ON_SALE;

    public void delete() {
        this.status = EnumMenuStatus.DELETED;
    }

    public boolean isDeleted() {
        return EnumMenuStatus.DELETED.equals(this.status);
    }

    public void updateOption(String optionName, Integer optionPrice, Integer taxPrice, boolean isRequired) {
        this.optionName = optionName;
        this.optionPrice = optionPrice;
        this.taxPrice = taxPrice;
        this.isRequired = isRequired;
    }
}

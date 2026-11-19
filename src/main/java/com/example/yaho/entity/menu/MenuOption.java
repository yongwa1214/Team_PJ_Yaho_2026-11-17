package com.example.yaho.entity.menu;

import jakarta.persistence.*;
import lombok.*;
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

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "menu_id", nullable = false)
    private Menu menu;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_id")
    private MenuOption parent;

    @OneToMany(mappedBy = "parent")
    @Builder.Default
    private List<MenuOption> children = new ArrayList<>();

    @Column(nullable = false, columnDefinition = "TINYINT(1) DEFAULT '0'")
    @Comment("필수 선택 여부(0: 선택, 1: 필수 선택)")
    private Integer isRequired;

    @Column(length = 100)
    private String optionName;

    @Column(nullable = false)
    private Integer optionPrice;

    @Column(nullable = false)
    private Integer taxPrice;
}
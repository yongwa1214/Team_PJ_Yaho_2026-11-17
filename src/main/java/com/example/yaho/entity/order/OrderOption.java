package com.example.yaho.entity.order;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class OrderOption {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long ooId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "om_id", nullable = false)
    private OrderMenu orderMenu;

    // 메뉴 옵션 hard delete 가능성을 위해 FK 없이 ID만 저장한다.
    @Column(nullable = false)
    private Long moId;

    // 주문 시점의 옵션 그룹명. ('맵기: 보통'의 '맵기') 기존 데이터는 null이다.
    @Column(length = 100)
    private String optionGroupName;

    // 주문 시점의 옵션명. 이후 옵션이 바뀌거나 삭제되어도 주문 내역은 유지된다.
    @Column(nullable = false, length = 100)
    private String optionName;

    // 주문 시점의 옵션 가격
    @Column(nullable = false)
    private Integer optionPrice;
}

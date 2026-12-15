package com.example.yaho.entity.order;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.ColumnDefault;

@Entity
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class OrderMenu {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long omId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    // 메뉴 hard delete 가능성을 위해 FK 없이 ID만 저장한다.
    @Column(nullable = false)
    private Long menuId;

    // 주문 시점의 메뉴명. 메뉴가 바뀌거나 삭제되어도 주문 내역에서 이름을 보여주기 위해 저장한다.
    // 기존 데이터가 있어도 컬럼이 추가되도록 기본값을 둔다.
    @Column(nullable = false, length = 100)
    @ColumnDefault("''")
    private String menuName;

    // 주문 수량
    @Column(nullable = false)
    private Integer menuAmount;

    // 주문 시점의 메뉴 합계 금액 (수량 반영)
    @Column(nullable = false)
    private Integer menuTotalPrice;

    // 주문 시점의 메뉴 단가. 이후 메뉴 가격이 바뀌어도 주문 내역은 유지된다.
    @Column(nullable = false)
    private Integer price;

    @Column(nullable = false)
    private Integer taxPrice;
}

package com.example.yaho.entity.order;

import com.example.yaho.configuration.enumCode.model.order.EnumCanceledBy;
import com.example.yaho.configuration.enumCode.model.order.EnumFulfillmentType;
import com.example.yaho.configuration.enumCode.model.order.EnumOrderStatus;
import com.example.yaho.entity.Address;
import com.example.yaho.entity.CreatedAt;
import com.example.yaho.entity.store.Store;
import com.example.yaho.entity.user.Users;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.ColumnDefault;

import java.time.LocalDateTime;

@Entity
// order는 SQL 예약어라 따옴표로 감싸야 한다.
@Table(name = "\"order\"")
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class Order extends CreatedAt {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long orderId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "store_id", nullable = false)
    private Store store;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private Users user;

    // 주문 시점의 가게명. 이후 가게명이 바뀌어도 주문 내역은 유지된다.
    @Column(nullable = false)
    private String storeName;

    @Column(nullable = false)
    private Integer totalPrice;

    // 주문 시점의 추가 요금. 배달이면 배달비, 직접수령이면 포장비다. 이후 요금이 바뀌어도 주문 내역은 유지된다.
    // 기존 데이터가 있어도 컬럼이 추가되도록 기본값을 둔다.
    @Builder.Default
    @Column(nullable = false)
    @ColumnDefault("0")
    private Integer extraFee = 0;

    // 수령 방식(직접수령, 배달). EnumFulfillmentType.CodeConverter(autoApply)로 code가 저장된다.
    @Builder.Default
    @Column(nullable = false, length = 20)
    private EnumFulfillmentType fulfillmentType = EnumFulfillmentType.PICKUP;

    @Column(length = 15)
    private String phone;

    // postcode, address, addressDetail
    @Embedded
    private Address address;

    @Column(columnDefinition = "TEXT")
    private String storeRequest;

    // 배달 기사 요청사항
    @Column(length = 255)
    private String riderRequest;

    // 수령 희망 시각. null이면 바로 수령
    private LocalDateTime pickupTime;

    // EnumOrderStatus.CodeConverter(autoApply)로 code("01"~"05")가 저장된다.
    // column에 columnDefinition
    @Builder.Default
    @Column(nullable = false, length = 20)
    private EnumOrderStatus orderStatus = EnumOrderStatus.PENDING;

    // 취소한 사람. 취소되지 않은 주문은 null이며, 취소 여부는 orderStatus로 판단한다.
    @Column(length = 10)
    private EnumCanceledBy canceledBy;

    // 취소 사유. 취소되지 않은 주문은 null
    @Column(length = 100)
    private String cancelReason;

    // 조리를 시작(주문 수락)한 시각
    private LocalDateTime acceptedAt;

    // 완료 예상 시각
    private LocalDateTime estimatedAt;

    // 완료한 시각
    private LocalDateTime completedAt;

    // 취소한 시각
    private LocalDateTime canceledAt;

    // 사용한 포인트
    @Builder.Default
    @Column(nullable = false)
    private Integer pointAmount = 0;

    // 적립 예정 포인트
    @Builder.Default
    @Column(nullable = false)
    private Integer getPoint = 0;

    // 주문접수 → 조리중 → 완료 순서로만 진행하며, 취소는 조리 시작 전에만 할 수 있다.
    // 배달 주문은 조리중 → 배달중 → 완료로도 진행할 수 있다.
    public boolean canChangeStatusTo(EnumOrderStatus next) {
        return switch (orderStatus) {
            case PENDING -> next == EnumOrderStatus.PREPARING || next == EnumOrderStatus.CANCELED;
            case PREPARING -> next == EnumOrderStatus.COMPLETED
                    || (next == EnumOrderStatus.DELIVERING && fulfillmentType == EnumFulfillmentType.DELIVERY);
            case DELIVERING -> next == EnumOrderStatus.COMPLETED;
            case COMPLETED, CANCELED -> false;
        };
    }

    // 취소한 사람과 사유를 남긴다. 사유는 없을 수 있다.
    public void recordCancel(EnumCanceledBy canceledBy, String cancelReason) {
        this.canceledBy = canceledBy;
        this.cancelReason = cancelReason;
    }

    public void changeEstimatedAt(LocalDateTime estimatedAt) {
        this.estimatedAt = estimatedAt;
    }

    public void changeStatus(EnumOrderStatus next) {
        this.orderStatus = next;
        switch (next) {
            case PREPARING -> this.acceptedAt = LocalDateTime.now();
            case COMPLETED -> this.completedAt = LocalDateTime.now();
            case CANCELED -> this.canceledAt = LocalDateTime.now();
            case PENDING, DELIVERING -> { }
        }
    }
}

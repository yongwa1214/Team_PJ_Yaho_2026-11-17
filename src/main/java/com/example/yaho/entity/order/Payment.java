package com.example.yaho.entity.order;

import com.example.yaho.configuration.enumCode.model.pay.EnumPaymentStatus;
import com.example.yaho.entity.CreatedAt;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.ColumnDefault;

import java.time.LocalDateTime;

@Entity
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class Payment extends CreatedAt {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long paymentId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    // 실제 결제 금액
    @Column(nullable = false)
    private Integer paymentAmount;

    // EnumPaymentStatus.CodeConverter(autoApply)로 code("01"~"04")가 저장된다.
    @Builder.Default
    @Column(nullable = false, length = 20)
    @ColumnDefault("'01'")
    private EnumPaymentStatus paymentStatus = EnumPaymentStatus.READY;

    // 결제 업체 거래 ID. 결제 전에는 null일 수 있다.
    @Column(length = 100)
    private String tid;

    // 결제 수단 (DB 컬럼이 boolean)
    @Builder.Default
    @Column(nullable = false)
    private Boolean paymentMethod = false;

    // 가맹점 결제 ID (현재는 UUID 36자)
    @Column(nullable = false, length = 64, unique = true)
    private String merchantPaymentId;

    // 결제 완료를 확인한 시각. 결제 전에는 null
    private LocalDateTime paidAt;

    // 결제 완료 시 PayPay의 실제 거래 ID로 tid를 바꾼다.
    public void complete(String tid) {
        this.paymentStatus = EnumPaymentStatus.COMPLETED;
        if (this.paidAt == null) {
            this.paidAt = LocalDateTime.now();
        }
        if (tid != null && !tid.isBlank()) {
            this.tid = tid;
        }
    }

    public void changeStatus(EnumPaymentStatus next) {
        this.paymentStatus = next;
    }
}

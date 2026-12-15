package com.example.yaho.application.pay.paypay;

import com.example.yaho.entity.order.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    // 주문의 결제 내역을 최신순으로 가져온다.
    @Query("SELECT p FROM Payment p WHERE p.order.orderId = :orderId ORDER BY p.paymentId DESC")
    List<Payment> findAllByOrderId(@Param("orderId") Long orderId);

    // 사용 포인트를 한 번에 차감한다. 동시에 다른 결제가 차감해도 값이 꼬이지 않도록 DB에서 계산하며, 0 아래로는 내려가지 않는다.
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("UPDATE Users u SET u.point = CASE WHEN u.point >= :amount THEN u.point - :amount ELSE 0 END WHERE u.userId = :userId")
    int usePoint(@Param("userId") Long userId, @Param("amount") int amount);

    // 사용자의 현재 보유 포인트
    @Query("SELECT COALESCE(u.point, 0) FROM Users u WHERE u.userId = :userId")
    int findPointByUserId(@Param("userId") Long userId);

    // 주문 메뉴의 세금 합계. 엔티티를 불러오지 않고 DB에서 합산한다.
    @Query("SELECT COALESCE(SUM(om.taxPrice), 0) FROM OrderMenu om WHERE om.order.orderId = :orderId")
    Long sumTaxPrice(@Param("orderId") Long orderId);
}

package com.example.yaho.application.pay.paypay;

import com.example.yaho.entity.order.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    // 주문의 결제 내역을 최신순으로 가져온다.
    @Query("SELECT p FROM Payment p WHERE p.order.orderId = :orderId ORDER BY p.paymentId DESC")
    List<Payment> findAllByOrderId(@Param("orderId") Long orderId);

}

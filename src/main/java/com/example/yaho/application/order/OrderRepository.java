package com.example.yaho.application.order;

import com.example.yaho.configuration.enumCode.model.order.EnumOrderStatus;
import com.example.yaho.configuration.enumCode.model.pay.EnumPaymentStatus;
import com.example.yaho.entity.order.Order;
import com.example.yaho.entity.order.Payment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long> {

    // 가게 이미지까지 한 번에 가져온다. (ManyToOne fetch join은 페이징과 함께 써도 안전하다)
    // 기간은 from 이상 to 미만이다.
    @Query(value = "SELECT o FROM Order o JOIN FETCH o.store WHERE o.user.userId = :userId"
            + " AND o.createdAt >= :from AND o.createdAt < :to",
            countQuery = "SELECT COUNT(o) FROM Order o WHERE o.user.userId = :userId"
            + " AND o.createdAt >= :from AND o.createdAt < :to")
    Page<Order> findPageByUserId(@Param("userId") Long userId
                               , @Param("from") LocalDateTime from
                               , @Param("to") LocalDateTime to
                               , Pageable pageable);

    // 가게의 주문 목록. 결제된 적이 있는 주문만 조회한다. (결제 전 주문은 사장에게 보이지 않는다)
    @Query(value = "SELECT o FROM Order o WHERE o.store.storeId = :storeId AND o.orderStatus IN :orderStatuses"
            + " AND o.createdAt >= :from AND o.createdAt < :to"
            + " AND EXISTS (SELECT p FROM Payment p WHERE p.order.orderId = o.orderId AND p.paymentStatus IN :paid)",
            countQuery = "SELECT COUNT(o) FROM Order o WHERE o.store.storeId = :storeId AND o.orderStatus IN :orderStatuses"
            + " AND o.createdAt >= :from AND o.createdAt < :to"
            + " AND EXISTS (SELECT p FROM Payment p WHERE p.order.orderId = o.orderId AND p.paymentStatus IN :paid)")
    Page<Order> findPageByStore(@Param("storeId") Long storeId
                              , @Param("orderStatuses") Collection<EnumOrderStatus> orderStatuses
                              , @Param("from") LocalDateTime from
                              , @Param("to") LocalDateTime to
                              , @Param("paid") Collection<EnumPaymentStatus> paid
                              , Pageable pageable);

    // 해당 상태 결제의 금액 합계
    @Query("SELECT COALESCE(SUM(p.paymentAmount), 0) FROM Payment p"
            + " WHERE p.order.orderId = :orderId AND p.paymentStatus = :status")
    long sumPaymentAmount(@Param("orderId") Long orderId, @Param("status") EnumPaymentStatus status);

    // 여러 주문의 결제를 한 번에 가져온다.
    @Query("SELECT p FROM Payment p WHERE p.order.orderId IN :orderIds AND p.paymentStatus IN :statuses")
    List<Payment> findPayments(@Param("orderIds") Collection<Long> orderIds
                             , @Param("statuses") Collection<EnumPaymentStatus> statuses);

    // 본인 주문만 조회한다. 남의 주문이면 비어 있다.
    @Query("SELECT o FROM Order o JOIN FETCH o.store WHERE o.orderId = :orderId AND o.user.userId = :userId")
    Optional<Order> findByOrderIdAndUserId(@Param("orderId") Long orderId, @Param("userId") Long userId);

    // 해당 상태의 결제가 있는지 확인한다. 결제 전 주문은 사장에게 알린 적이 없어 취소 알림 대상에서 뺀다.
    @Query("SELECT COUNT(p) > 0 FROM Payment p WHERE p.order.orderId = :orderId AND p.paymentStatus = :status")
    boolean existsPaymentByOrderIdAndStatus(@Param("orderId") Long orderId
                                          , @Param("status") EnumPaymentStatus status);

    @Query("SELECT COUNT(p) > 0 FROM Payment p WHERE p.order.orderId = :orderId")
    boolean existsPaymentByOrderId(@Param("orderId") Long orderId);

    // 보유 포인트가 충분할 때만 차감한다. 동시에 주문해도 중복 사용되지 않도록 DB에서 한 번에 처리한다. (0이면 부족)
    @Modifying(flushAutomatically = true)
    @Query("UPDATE Users u SET u.point = u.point - :amount WHERE u.userId = :userId AND u.point >= :amount")
    int deductPoint(@Param("userId") Long userId, @Param("amount") int amount);

    @Modifying(flushAutomatically = true)
    @Query("UPDATE Users u SET u.point = COALESCE(u.point, 0) + :amount WHERE u.userId = :userId")
    int refundPoint(@Param("userId") Long userId, @Param("amount") int amount);

    // 상태 변경용 조회. 동시에 들어온 요청이 같은 상태를 보고 바꾸지 않도록 행을 잠근다.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT o FROM Order o WHERE o.orderId = :orderId")
    Optional<Order> findByIdForUpdate(@Param("orderId") Long orderId);
}

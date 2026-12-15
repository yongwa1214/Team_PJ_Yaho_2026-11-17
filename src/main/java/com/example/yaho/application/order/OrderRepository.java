package com.example.yaho.application.order;

import com.example.yaho.entity.order.Order;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long> {

    // 가게 이미지까지 한 번에 가져온다. (ManyToOne fetch join은 페이징과 함께 써도 안전하다)
    @Query(value = "SELECT o FROM Order o JOIN FETCH o.store WHERE o.user.userId = :userId",
            countQuery = "SELECT COUNT(o) FROM Order o WHERE o.user.userId = :userId")
    Page<Order> findPageByUserId(@Param("userId") Long userId, Pageable pageable);

    // 본인 주문만 조회한다. 남의 주문이면 비어 있다.
    @Query("SELECT o FROM Order o JOIN FETCH o.store WHERE o.orderId = :orderId AND o.user.userId = :userId")
    Optional<Order> findByOrderIdAndUserId(@Param("orderId") Long orderId, @Param("userId") Long userId);

    // 상태 변경용 조회. 동시에 들어온 요청이 같은 상태를 보고 바꾸지 않도록 행을 잠근다.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT o FROM Order o WHERE o.orderId = :orderId")
    Optional<Order> findByIdForUpdate(@Param("orderId") Long orderId);
}

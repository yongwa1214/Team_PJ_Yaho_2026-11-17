package com.example.yaho.application.order;

import com.example.yaho.entity.order.OrderMenu;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface OrderMenuRepository extends JpaRepository<OrderMenu, Long> {

    // 주문 목록의 메뉴 요약용. 주문마다 조회하지 않고 한 번에 가져온다.
    @Query("SELECT om FROM OrderMenu om WHERE om.order.orderId IN :orderIds ORDER BY om.omId")
    List<OrderMenu> findAllByOrderIds(@Param("orderIds") Collection<Long> orderIds);
}

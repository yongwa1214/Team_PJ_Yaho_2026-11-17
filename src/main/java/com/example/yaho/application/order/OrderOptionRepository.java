package com.example.yaho.application.order;

import com.example.yaho.entity.order.OrderOption;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface OrderOptionRepository extends JpaRepository<OrderOption, Long> {

    // 주문 상세의 옵션 조회용. 메뉴마다 조회하지 않고 한 번에 가져온다.
    @Query("SELECT oo FROM OrderOption oo WHERE oo.orderMenu.omId IN :omIds ORDER BY oo.ooId")
    List<OrderOption> findAllByOrderMenuIds(@Param("omIds") Collection<Long> omIds);
}

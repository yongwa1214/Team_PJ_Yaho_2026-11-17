package com.example.yaho.application.cart;

import com.example.yaho.entity.cart.CartOption;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface CartOptionRepository extends JpaRepository<CartOption, Long> {
    @Query("SELECT co FROM CartOption co WHERE co.cart.cartId = :cartId")
    List<CartOption> findAllByCartId(@Param("cartId") Long cartId);
}

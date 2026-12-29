package com.example.yaho.application.cart;

import com.example.yaho.entity.cart.Cart;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;


public interface CartRepository extends JpaRepository<Cart, Long> {

    // 삭제 대상 조회는 options를 함께 가져온다. (cascade 삭제 시 장바구니마다 조회하는 N+1 방지)
    @Query("SELECT DISTINCT c FROM Cart c LEFT JOIN FETCH c.options WHERE c.user.userId = :userId")
    List<Cart> findAllByUserId(@Param("userId") Long userId);

    boolean existsByUser_UserIdAndStore_StoreIdNot(Long userId, Long storeId);

    @Query("SELECT c FROM Cart c WHERE c.cartId = :cartId AND c.user.userId = :userId")
    Optional<Cart> findByCartIdAndUserId(@Param("cartId") Long cartId, @Param("userId") Long userId);

    @Query("SELECT DISTINCT c FROM Cart c LEFT JOIN FETCH c.options WHERE c.menu.menuId IN :menuIds")
    List<Cart> findAllByMenuIds(@Param("menuIds") Collection<Long> menuIds);

    @Query("""
        SELECT DISTINCT c
        FROM Cart c
        LEFT JOIN FETCH c.options
        WHERE c.cartId IN (
            SELECT o.cart.cartId FROM CartOption o WHERE o.menuOption.moId IN :moIds
        )
    """)
    List<Cart> findAllByMenuOptionIds(@Param("moIds") Collection<Long> moIds);

    @Query("""
        SELECT DISTINCT c
        FROM Cart c
        LEFT JOIN FETCH c.store
        LEFT JOIN FETCH c.menu
        LEFT JOIN FETCH c.options option
        LEFT JOIN FETCH option.menuOption menuOption
        LEFT JOIN FETCH menuOption.parent
        WHERE c.user.userId = :userId
    """)
    List<Cart> findAllWithOptions(@Param("userId") Long userId);
}

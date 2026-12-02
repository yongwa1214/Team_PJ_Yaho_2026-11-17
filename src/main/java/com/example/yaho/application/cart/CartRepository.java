package com.example.yaho.application.cart;

import com.example.yaho.entity.cart.Cart;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;


public interface CartRepository extends JpaRepository<Cart, Long> {

    @Query("SELECT c FROM Cart c WHERE c.user.userId = :userId")
    List<Cart> findAllByUserId(@Param("userId") Long userId);

    boolean existsByUser_UserIdAndStore_StoreIdNot(Long userId, Long storeId);

    @Query("SELECT c FROM Cart c WHERE c.cartId = :cartId AND c.user.userId = :userId")
    Optional<Cart> findByCartIdAndUserId(@Param("cartId") Long cartId, @Param("userId") Long userId);

    @Query("SELECT c FROM Cart c WHERE c.menu.menuId IN :menuIds")
    List<Cart> findAllByMenuIds(@Param("menuIds") Collection<Long> menuIds);

    @Query("""
        SELECT DISTINCT c
        FROM Cart c
        JOIN c.options o
        WHERE o.menuOption.moId IN :moIds
    """)
    List<Cart> findAllByMenuOptionIds(@Param("moIds") Collection<Long> moIds);

    @Query("""
        SELECT DISTINCT c
        FROM Cart c
        LEFT JOIN FETCH c.menu
        LEFT JOIN FETCH c.options option
        LEFT JOIN FETCH option.menuOption
        WHERE c.user.userId = :userId
    """)
    List<Cart> findAllWithOptions(@Param("userId") Long userId);
}

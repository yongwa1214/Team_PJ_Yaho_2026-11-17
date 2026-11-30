package com.example.yaho.application.cart;

import com.example.yaho.entity.cart.CartOption;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface CartOptionRepository extends JpaRepository<CartOption, Long> {

}

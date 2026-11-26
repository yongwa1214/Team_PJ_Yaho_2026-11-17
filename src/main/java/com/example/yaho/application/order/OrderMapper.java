package com.example.yaho.application.order;


import com.example.yaho.application.order.model.OrderReq;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface OrderMapper {

    Long insertOrder(OrderReq req);

}
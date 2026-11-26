package com.example.yaho.application.order;


import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface OrderMapper {

    Long insertOrder(OrderReq req);

}
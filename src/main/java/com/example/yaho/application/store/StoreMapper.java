package com.example.yaho.application.store;

import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface StoreMapper {

    List<String> getCategories();

}
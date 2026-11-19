package com.example.yaho.application.pay;

import lombok.RequiredArgsConstructor;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PayService {

    private  final PayMapper payMapper;
}

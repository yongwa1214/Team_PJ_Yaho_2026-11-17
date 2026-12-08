package com.example.yaho.application.pay.paypay;

import com.example.yaho.configuration.constants.ConstPayPay;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PayPayService {
    public final PayPayFeignController payPayFeignController;
    private final ConstPayPay constPayPay;
}

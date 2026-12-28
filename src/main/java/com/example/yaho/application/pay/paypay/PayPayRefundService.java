package com.example.yaho.application.pay.paypay;

import com.example.yaho.application.pay.paypay.model.MoneyAmount;
import com.example.yaho.application.pay.paypay.model.RefundReq;
import com.example.yaho.application.pay.paypay.model.RefundRes;
import com.example.yaho.configuration.enumCode.model.pay.EnumPaymentStatus;
import com.example.yaho.configuration.exception.BusinessException;
import com.example.yaho.configuration.exception.ErrorCode;
import com.example.yaho.entity.order.Payment;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Instant;

// PayPay 환불. OrderService와 PayPayService가 함께 쓰므로 따로 둔다.
// 호출하는 쪽의 트랜잭션 안에서 실행하며, 실패하면 예외를 던져 주문 상태 변경까지 되돌린다.
@Slf4j
@Service
@RequiredArgsConstructor
public class PayPayRefundService {

    private final PayPayFeignController payPayFeignController;
    private final PaymentRepository paymentRepository;

    public void refundCompletedPayments(Long orderId) {
        paymentRepository.findAllByOrderId(orderId).stream()
                .filter(payment -> EnumPaymentStatus.COMPLETED.equals(payment.getPaymentStatus()))
                .forEach(this::refund);
    }

    // merchantRefundId로 merchantPaymentId를 쓴다. 다시 요청해도 PayPay가 이전 결과를 돌려주므로 두 번 환불되지 않는다.
    public void refund(Payment payment) {
        RefundRes res;
        try {
            res = payPayFeignController.refund(new RefundReq(
                    payment.getMerchantPaymentId()
                    , payment.getTid()
                    , new MoneyAmount(payment.getPaymentAmount(), "JPY")
                    , Instant.now().getEpochSecond()
                    , "주문 취소"));
        } catch (Exception e) {
            log.error("PayPay 환불 요청 실패 merchantPaymentId={}", payment.getMerchantPaymentId(), e);
            throw new BusinessException(ErrorCode.PAYPAY_REFUND_FAILED);
        }
        if (res == null || res.resultInfo() == null || !isAccepted(res.resultInfo().code())
                || (res.data() != null && "FAILED".equals(res.data().status()))) {
            log.error("PayPay 환불 응답 오류 merchantPaymentId={}, res={}", payment.getMerchantPaymentId(), res);
            throw new BusinessException(ErrorCode.PAYPAY_REFUND_FAILED);
        }
        payment.changeStatus(EnumPaymentStatus.REFUNDED);
    }

    private boolean isAccepted(String code) {
        return "SUCCESS".equals(code) || "REQUEST_ACCEPTED".equals(code);
    }
}

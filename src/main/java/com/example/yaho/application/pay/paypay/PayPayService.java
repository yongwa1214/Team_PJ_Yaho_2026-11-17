package com.example.yaho.application.pay.paypay;

import com.example.yaho.application.cart.CartRepository;
import com.example.yaho.application.order.OrderRepository;
import com.example.yaho.application.order.OrderService;
import com.example.yaho.application.pay.paypay.model.CreateCodeReq;
import com.example.yaho.application.pay.paypay.model.CreateCodeRes;
import com.example.yaho.application.pay.paypay.model.GetPaymentRes;
import com.example.yaho.application.pay.paypay.model.MoneyAmount;
import com.example.yaho.application.pay.paypay.model.PayPayGetRes;
import com.example.yaho.application.pay.paypay.model.PayPayPostReq;
import com.example.yaho.application.pay.paypay.model.PayPayPostRes;
import com.example.yaho.application.sse.SseService;
import com.example.yaho.application.sse.model.SseNotificationDto;
import com.example.yaho.configuration.constants.ConstPayPay;
import com.example.yaho.configuration.enumCode.model.sse.SseEventType;
import com.example.yaho.configuration.enumCode.model.order.EnumOrderStatus;
import com.example.yaho.configuration.enumCode.model.pay.EnumPaymentStatus;
import com.example.yaho.configuration.enumCode.model.user.EnumUserRole;
import com.example.yaho.configuration.exception.BusinessException;
import com.example.yaho.configuration.exception.ErrorCode;
import com.example.yaho.configuration.jwt.JwtUserDetails;
import com.example.yaho.entity.order.Order;
import com.example.yaho.entity.order.Payment;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;

@Slf4j
@Service
@RequiredArgsConstructor
public class PayPayService {
    private static final String CURRENCY = "JPY";
    private static final String CODE_TYPE = "ORDER_QR";
    private static final String REDIRECT_TYPE = "WEB_LINK";
    private static final String RESULT_SUCCESS = "SUCCESS";

    public final PayPayFeignController payPayFeignController;
    private final ConstPayPay constPayPay;
    private final OrderRepository orderRepository;
    private final CartRepository cartRepository;
    private final PaymentRepository paymentRepository;
    private final TransactionTemplate transactionTemplate;
    private final SseService sseService;
    private final OrderService orderService;
    private final PayPayRefundService payPayRefundService;

    // 주문의 PayPay 결제 코드를 만들고 결제대기 상태의 Payment를 저장한다.
    // PayPay 외부 호출 동안 DB 커넥션을 잡지 않도록 @Transactional을 쓰지 않는다. (저장은 repository 단위로 커밋된다)
    public PayPayPostRes postPayment(PayPayPostReq req, JwtUserDetails jwtUserDetails) {
        Long orderId = req.getOrderId();
        Order order = findMyOrder(orderId, jwtUserDetails);

        // 취소됐거나 이미 진행 중인 주문은 결제할 수 없다.
        if (!EnumOrderStatus.PENDING.equals(order.getOrderStatus())) {
            throw new BusinessException(ErrorCode.PAYMENT_NOT_AVAILABLE);
        }

        // 이전에 만든 결제대기 건이 이미 결제됐을 수 있으므로 PayPay 상태를 먼저 맞춘다.
        List<Payment> payments = paymentRepository.findAllByOrderId(orderId);
        syncReadyPayments(payments);
        if (payments.stream().anyMatch(p -> EnumPaymentStatus.COMPLETED.equals(p.getPaymentStatus()))) {
            throw new BusinessException(ErrorCode.PAYMENT_ALREADY_COMPLETED);
        }

        // 금액은 프론트 값이 아니라 주문에서 계산한다. 포인트로 전액 결제하는 경우는 PayPay 결제 대상이 아니다.
        int paymentAmount = order.getTotalPrice() - order.getPointAmount();
        if (paymentAmount <= 0) {
            throw new BusinessException(ErrorCode.INVALID_ORDER_REQUEST);
        }

        // Payment.merchantPaymentId가 36자라 접두어 없이 UUID만 쓴다.
        String merchantPaymentId = UUID.randomUUID().toString();

        CreateCodeRes res = createCode(CreateCodeReq.builder()
                .merchantPaymentId(merchantPaymentId)
                .amount(new MoneyAmount(paymentAmount, CURRENCY))
                .codeType(CODE_TYPE)
                .orderDescription(order.getStoreName() + " 주문")
                .redirectUrl(createRedirectUrl(orderId))
                .redirectType(REDIRECT_TYPE)
                .build());

        // TODO 응답 확인용 임시 코드. 확인이 끝나면 삭제한다. (브레이크포인트는 아래 log 줄에 건다)
        log.info("PayPay 결제 코드 생성 응답 resultInfo={}, data={}", res.resultInfo(), res.data());

        // 결제 전에는 실제 거래 ID가 없어 코드 ID를 tid에 임시로 저장하고, 결제 완료 시 거래 ID로 바꾼다.
        transactionTemplate.executeWithoutResult(status -> {
            Order locked = orderRepository.findByIdForUpdate(orderId)
                    .orElseThrow(() -> new BusinessException(ErrorCode.ORDER_NOT_FOUND));
            if (!EnumOrderStatus.PENDING.equals(locked.getOrderStatus())) {
                throw new BusinessException(ErrorCode.PAYMENT_NOT_AVAILABLE);
            }
            // 이전 결제가 모두 실패해 포인트를 돌려줬다면 다시 차감한다.
            if (!orderService.isPointHeld(orderId)) {
                orderService.holdPoint(locked);
            }
            paymentRepository.save(Payment.builder()
                    .order(locked)
                    .paymentAmount(paymentAmount)
                    .tid(res.data().codeId())
                    .merchantPaymentId(merchantPaymentId)
                    .build());
        });

        return PayPayPostRes.builder()
                .orderId(orderId)
                .merchantPaymentId(merchantPaymentId)
                .url(res.data().url())
                .deeplink(res.data().deeplink())
                .expiryDate(res.data().expiryDate())
                .build();
    }

    // 주문의 결제 상태를 돌려준다. 결제대기 건은 PayPay에 상태를 물어 최신으로 맞춘 뒤 응답한다.
    public PayPayGetRes getPayment(Long orderId, JwtUserDetails jwtUserDetails) {
        findMyOrder(orderId, jwtUserDetails);

        List<Payment> payments = paymentRepository.findAllByOrderId(orderId);
        if (payments.isEmpty()) {
            throw new BusinessException(ErrorCode.PAYMENT_NOT_FOUND);
        }
        syncReadyPayments(payments);

        // 완료, 환불 순으로 우선하고, 둘 다 없으면 가장 최근 결제의 상태를 알려준다.
        EnumPaymentStatus status = payments.stream()
                .map(Payment::getPaymentStatus)
                .filter(found -> EnumPaymentStatus.COMPLETED.equals(found)
                        || EnumPaymentStatus.REFUNDED.equals(found))
                .sorted()
                .findFirst()
                .orElse(payments.get(0).getPaymentStatus());

        return PayPayGetRes.builder()
                .orderId(orderId)
                .paymentStatus(status)
                .build();
    }

    // 로그인 사용자의 주문을 조회한다. 남의 주문이면 존재하지 않는 것으로 취급한다.
    private Order findMyOrder(Long orderId, JwtUserDetails jwtUserDetails) {
        if (jwtUserDetails == null) {
            throw new BusinessException(ErrorCode.LOGIN_REQUIRED);
        }
        if (EnumUserRole.OWNER.equals(jwtUserDetails.getRole())) {
            throw new BusinessException(ErrorCode.ACCESS_DENIED);
        }
        return orderRepository.findByOrderIdAndUserId(orderId, jwtUserDetails.getUserId())
                .orElseThrow(() -> new BusinessException(ErrorCode.ORDER_NOT_FOUND));
    }

    // 결제에 성공하면 사용자의 장바구니를 옵션과 함께 삭제한다. 이미 결제된 뒤라 실패해도 결제 처리는 막지 않는다.
    private void clearCart(Long userId) {
        try {
            cartRepository.deleteAll(cartRepository.findAllByUserId(userId));
        } catch (Exception e) {
            log.error("결제 완료 후 장바구니 삭제 실패 userId={}", userId, e);
        }
    }

    // 돌아온 프론트가 어느 주문인지 알 수 있도록 설정된 주소에 orderId를 붙인다.
    private String createRedirectUrl(Long orderId) {
        return UriComponentsBuilder.fromUriString(constPayPay.redirectUrl)
                .queryParam("orderId", orderId)
                .toUriString();
    }

    private CreateCodeRes createCode(CreateCodeReq request) {
        CreateCodeRes res;
        try {
            res = payPayFeignController.createCode(request);
        } catch (Exception e) {
            log.error("PayPay 결제 코드 생성 실패 merchantPaymentId={}", request.merchantPaymentId(), e);
            throw new BusinessException(ErrorCode.PAYPAY_REQUEST_FAILED);
        }
        if (res == null || res.data() == null || res.resultInfo() == null
                || !RESULT_SUCCESS.equals(res.resultInfo().code())) {
            log.error("PayPay 결제 코드 생성 응답 오류 merchantPaymentId={}, resultInfo={}"
                    , request.merchantPaymentId(), res == null ? null : res.resultInfo());
            throw new BusinessException(ErrorCode.PAYPAY_REQUEST_FAILED);
        }
        return res;
    }

    // 결제대기 건마다 PayPay 상태를 조회해 DB에 반영한다.
    private void syncReadyPayments(List<Payment> payments) {
        for (Payment payment : payments) {
            if (EnumPaymentStatus.READY.equals(payment.getPaymentStatus())) {
                syncPayment(payment);
            }
        }
    }

    // 결제 완료 처리. 포인트는 주문 생성 때 이미 차감했다.
    // 폴링이 겹쳐도 알림이 두 번 가지 않도록 주문 행을 잠그고, 주문의 첫 결제 완료일 때만 알린다.
    private void completePayment(Payment payment, String tid) {
        // 주문의 첫 결제 완료일 때만 커밋 후 사장에게 보낼 알림 데이터를 담는다.
        AtomicReference<SseNotificationDto> notification = new AtomicReference<>();
        transactionTemplate.executeWithoutResult(status -> {
            Order order = orderRepository.findByIdForUpdate(payment.getOrder().getOrderId())
                    .orElseThrow(() -> new BusinessException(ErrorCode.ORDER_NOT_FOUND));
            Payment current = paymentRepository.findById(payment.getPaymentId())
                    .orElseThrow(() -> new BusinessException(ErrorCode.PAYMENT_NOT_FOUND));
            if (!EnumPaymentStatus.READY.equals(current.getPaymentStatus())) {
                return;
            }

            // 취소한 주문의 QR로 뒤늦게 결제된 건은 바로 환불한다.
            if (EnumOrderStatus.CANCELED.equals(order.getOrderStatus())) {
                current.complete(tid);
                payPayRefundService.refund(current);
                paymentRepository.save(current);
                return;
            }

            boolean firstCompletion = paymentRepository.findAllByOrderId(order.getOrderId()).stream()
                    .noneMatch(p -> EnumPaymentStatus.COMPLETED.equals(p.getPaymentStatus()));
            current.complete(tid);
            paymentRepository.save(current);

            if (firstCompletion) {
                notification.set(orderService.toSseNotification(order));
            }
        });
        // 응답에 쓰이는 메모리상의 결제 상태도 맞춘다.
        payment.complete(tid);
        paymentRepository.findById(payment.getPaymentId())
                .ifPresent(saved -> payment.changeStatus(saved.getPaymentStatus()));

        // 트랜잭션이 커밋된 뒤에 장바구니를 비우고 사장에게 새 주문을 알린다.
        if (notification.get() != null) {
            clearCart(notification.get().getUserId());
            notifyNewOrder(notification.get());
        }
    }

    // 결제 실패·취소 처리. 대기나 완료 상태의 결제가 더 없으면 사용 포인트를 돌려준다.
    private void failPayment(Payment payment, EnumPaymentStatus result) {
        transactionTemplate.executeWithoutResult(status -> {
            Order order = orderRepository.findByIdForUpdate(payment.getOrder().getOrderId())
                    .orElseThrow(() -> new BusinessException(ErrorCode.ORDER_NOT_FOUND));
            Payment current = paymentRepository.findById(payment.getPaymentId())
                    .orElseThrow(() -> new BusinessException(ErrorCode.PAYMENT_NOT_FOUND));
            // 이미 처리된 건은 다시 돌려주지 않는다.
            if (!EnumPaymentStatus.READY.equals(current.getPaymentStatus())) {
                return;
            }
            current.changeStatus(result);
            paymentRepository.saveAndFlush(current);
            // 취소된 주문은 취소할 때 이미 돌려줬다.
            if (EnumOrderStatus.PENDING.equals(order.getOrderStatus())
                    && !orderService.isPointHeld(order.getOrderId())) {
                orderService.returnPoint(order);
            }
        });
        payment.changeStatus(result);
    }

    // 알림 실패가 이미 완료된 결제 처리에 영향을 주지 않도록 예외는 로그만 남긴다.
    private void notifyNewOrder(SseNotificationDto notification) {
        try {
            sseService.sendNotification(EnumUserRole.OWNER, SseEventType.NEW_ORDER, notification);
        } catch (Exception e) {
            log.error("신규 주문 SSE 알림 전송 실패 orderId={}, storeId={}"
                    , notification.getOrderId(), notification.getStoreId(), e);
        }
    }

    private void syncPayment(Payment payment) {
        GetPaymentRes res;
        try {
            res = payPayFeignController.getPayment(payment.getMerchantPaymentId());
        } catch (Exception e) {
            // 아직 결제 전인 코드는 조회되지 않을 수 있어 실패해도 결제대기로 둔다.
            log.warn("PayPay 결제 상태 조회 실패 merchantPaymentId={}, 사유={}"
                    , payment.getMerchantPaymentId(), e.getMessage());
            return;
        }
        if (res == null || res.data() == null || res.data().status() == null) {
            return;
        }

        switch (res.data().status()) {
            case "COMPLETED" -> completePayment(payment, res.data().paymentId());
            case "CANCELED" -> failPayment(payment, EnumPaymentStatus.CANCELED);
            case "FAILED", "EXPIRED" -> failPayment(payment, EnumPaymentStatus.FAILED);
            default -> {
                // CREATED, AUTHORIZED 등은 아직 진행 중이므로 결제대기로 둔다.
            }
        }
    }
}

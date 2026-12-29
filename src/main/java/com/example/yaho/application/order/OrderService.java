package com.example.yaho.application.order;

import com.example.yaho.application.cart.CartRepository;
import com.example.yaho.application.menu.MenuRepository;
import com.example.yaho.application.order.model.OrderCancelPatchReq;
import com.example.yaho.application.order.model.OrderDetailGetRes;
import com.example.yaho.configuration.enumCode.model.order.EnumCanceledBy;
import com.example.yaho.application.order.model.OrderGetRes;
import com.example.yaho.application.order.model.OrderListDto;
import com.example.yaho.application.order.model.OrderMenuDto;
import com.example.yaho.application.order.model.OrderOptionDto;
import com.example.yaho.application.order.model.OrderPatchReq;
import com.example.yaho.application.order.model.OrderPatchRes;
import com.example.yaho.application.order.model.OrderPostReq;
import com.example.yaho.application.order.model.OrderPostRes;
import com.example.yaho.application.order.model.OrderRefundDto;
import com.example.yaho.application.pay.paypay.PayPayRefundService;
import com.example.yaho.application.order.model.OrderStoreGetReq;
import com.example.yaho.application.order.model.OrderStoreGetRes;
import com.example.yaho.application.order.model.OrderStoreListDto;
import com.example.yaho.application.store.StoreRepository;
import com.example.yaho.application.sse.model.SseNotificationDto;
import com.example.yaho.application.sse.model.SseOrderEvent;
import com.example.yaho.application.user.UserRepository;
import com.example.yaho.configuration.constants.ConstComment;
import com.example.yaho.configuration.enumCode.model.menu.EnumMenuStatus;
import com.example.yaho.configuration.enumCode.model.order.EnumFulfillmentType;
import com.example.yaho.configuration.enumCode.model.order.EnumOrderStatus;
import com.example.yaho.configuration.enumCode.model.pay.EnumPaymentStatus;
import com.example.yaho.configuration.enumCode.model.sse.SseEventType;
import com.example.yaho.configuration.enumCode.model.user.EnumUserRole;
import com.example.yaho.configuration.exception.BusinessException;
import com.example.yaho.configuration.exception.ErrorCode;
import com.example.yaho.configuration.jwt.JwtUserDetails;
import com.example.yaho.entity.Address;
import com.example.yaho.entity.cart.Cart;
import com.example.yaho.entity.cart.CartOption;
import com.example.yaho.entity.menu.Menu;
import com.example.yaho.entity.menu.MenuOption;
import com.example.yaho.entity.order.Order;
import com.example.yaho.entity.order.Payment;
import com.example.yaho.entity.order.OrderMenu;
import com.example.yaho.entity.order.OrderOption;
import com.example.yaho.entity.store.Store;
import com.example.yaho.entity.user.Users;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Objects;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderService {

    // 직접수령 주문의 포장비
    public static final int PACKING_FEE = 200;
    // 포인트 사용 단위
    private static final int POINT_UNIT = 100;
    // 기간 조건이 없을 때 쓰는 범위
    private static final LocalDateTime MIN_DATE_TIME = LocalDate.of(1970, 1, 1).atStartOfDay();
    private static final LocalDateTime MAX_DATE_TIME = LocalDate.of(9999, 1, 1).atStartOfDay();

    private final OrderRepository orderRepository;
    private final OrderMenuRepository orderMenuRepository;
    private final OrderOptionRepository orderOptionRepository;
    private final CartRepository cartRepository;
    private final MenuRepository menuRepository;
    private final UserRepository userRepository;
    private final StoreRepository storeRepository;
    private final ConstComment constComment;
    private final ApplicationEventPublisher eventPublisher;
    private final PayPayRefundService payPayRefundService;

    // 로그인 사용자의 장바구니로 주문을 생성한다. 금액은 DB의 현재 가격으로 서버에서 계산한다.
    // 사용 포인트는 주문 생성 때 차감한다. 결제 완료 전이므로 장바구니는 건드리지 않는다.
    @Transactional
    public OrderPostRes postOrder(OrderPostReq req, JwtUserDetails jwtUserDetails) {
        if (jwtUserDetails == null) {
            throw new BusinessException(ErrorCode.LOGIN_REQUIRED);
        }
        if (EnumUserRole.OWNER.equals(jwtUserDetails.getRole())) {
            throw new BusinessException(ErrorCode.ACCESS_DENIED);
        }

        Users user = userRepository.findById(jwtUserDetails.getUserId())
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));

        List<Cart> carts = cartRepository.findAllWithOptions(user.getUserId());
        if (carts.isEmpty()) {
            throw new BusinessException(ErrorCode.CART_EMPTY);
        }

        Store store = carts.get(0).getStore();
        if (!store.isOpen()) {
            throw new BusinessException(ErrorCode.STORE_CLOSED);
        }

        boolean delivery = EnumFulfillmentType.DELIVERY.equals(req.getFulfillmentType());
        if (!delivery && !store.isPickup()) {
            throw new BusinessException(ErrorCode.PICKUP_NOT_AVAILABLE);
        }
        if (delivery &&(isBlank(req.getPostcode()) || isBlank(req.getAddress()))) {
            throw new BusinessException(ErrorCode.INVALID_ORDER_REQUEST);
        }

        // 메뉴·옵션 검증과 금액 계산
        List<OrderLine> lines = new ArrayList<>();
        int menuSum = 0;
        for (Cart cart : carts) {
            Menu menu = cart.getMenu();
            if (menu.isDeleted() || !EnumMenuStatus.ON_SALE.equals(menu.getStatus())) {
                throw new BusinessException(ErrorCode.ORDER_MENU_UNAVAILABLE);
            }

            int unitPrice = menu.getPrice();
            for (CartOption cartOption : cart.getOptions()) {
                MenuOption option = cartOption.getMenuOption();
                if (option.isDeleted() || !EnumMenuStatus.ON_SALE.equals(option.getStatus())) {
                    throw new BusinessException(ErrorCode.ORDER_MENU_UNAVAILABLE);
                }
                unitPrice += option.getOptionPrice();
            }

            int lineTotalPrice = unitPrice * cart.getQuantity();
            menuSum += lineTotalPrice;
            lines.add(new OrderLine(cart, lineTotalPrice));
        }

        if (menuSum < store.getMinOrderPrice()) {
            throw new BusinessException(ErrorCode.MIN_ORDER_PRICE_NOT_MET);
        }

        int extraFee = delivery ? store.getDeliveryFee() : PACKING_FEE;
        int totalPrice = menuSum + extraFee;
        int pointAmount = req.getPointAmount() == null ? 0 : req.getPointAmount();
        int userPoint = user.getPoint() == null ? 0 : user.getPoint();
        if (pointAmount % POINT_UNIT != 0) {
            throw new BusinessException(ErrorCode.POINT_INVALID_UNIT);
        }
        if (pointAmount > userPoint) {
            throw new BusinessException(ErrorCode.POINT_NOT_ENOUGH);
        }
        // 포인트는 배달비와 포장비에는 쓸 수 없다.
        if (pointAmount > menuSum) {
            throw new BusinessException(ErrorCode.POINT_EXCEEDS_MENU_PRICE);
        }

        Order order = orderRepository.save(Order.builder()
                .store(store)
                .user(user)
                .storeName(store.getStoreName())
                .totalPrice(totalPrice)
                .extraFee(extraFee)
                .fulfillmentType(req.getFulfillmentType())
                .phone(req.getPhone())
                .address(Address.builder()
                        .postcode(req.getPostcode())
                        .address(req.getAddress())
                        .addressDetail(req.getAddressDetail())
                        .build())
                .storeRequest(req.getStoreRequest())
                .riderRequest(delivery ? req.getRiderRequest() : null)
                .pickupTime(delivery ? null : req.getPickupTime())
                .pointAmount(pointAmount)
                .build());
        holdPoint(order);

        for (OrderLine line : lines) {
            Cart cart = line.cart();
            OrderMenu orderMenu = orderMenuRepository.save(OrderMenu.builder()
                    .order(order)
                    .menuId(cart.getMenu().getMenuId())
                    .menuName(cart.getMenu().getMenuName())
                    .menuAmount(cart.getQuantity())
                    .lineTotalPrice(line.lineTotalPrice())
                    .basePrice(cart.getMenu().getPrice())
                    .build());
            orderOptionRepository.saveAll(cart.getOptions().stream()
                    .map(cartOption -> OrderOption.builder()
                            .orderMenu(orderMenu)
                            .moId(cartOption.getMenuOption().getMoId())
                            .optionGroupName(cartOption.getMenuOption().getParent() == null
                                    ? null : cartOption.getMenuOption().getParent().getOptionName())
                            .optionName(cartOption.getMenuOption().getOptionName())
                            .optionPrice(cartOption.getMenuOption().getOptionPrice())
                            .build())
                    .toList());
        }

        return OrderPostRes.builder()
                .orderId(order.getOrderId())
                .totalPrice(totalPrice)
                .pointAmount(pointAmount)
                .paymentAmount(totalPrice - pointAmount)
                .build();
    }

    // 로그인 사용자의 주문 목록을 최신순으로 조회한다. 한 페이지 건수는 ConstComment.needForViewCount다.
    @Transactional(readOnly = true)
    public OrderGetRes getOrders(Integer page, String month, JwtUserDetails jwtUserDetails) {
        if (jwtUserDetails == null) {
            throw new BusinessException(ErrorCode.LOGIN_REQUIRED);
        }

        int pageNo = page == null ? constComment.startIndex : page;
        if (pageNo < constComment.startIndex) {
            throw new BusinessException(ErrorCode.INVALID_ORDER_REQUEST);
        }
        // startIndex가 0이 아니어도 Spring Data의 페이지 번호는 0부터 시작한다.
        PageRequest pageRequest = PageRequest.of(pageNo - constComment.startIndex, constComment.needForViewCount,
                Sort.by(Sort.Direction.DESC, "createdAt").and(Sort.by(Sort.Direction.DESC, "orderId")));
        // month("2026-12")를 생략하면 전체 기간이다.
        YearMonth yearMonth = toYearMonth(month);
        Page<Order> orderPage = orderRepository.findPageByUserId(jwtUserDetails.getUserId(),
                yearMonth == null ? MIN_DATE_TIME : yearMonth.atDay(1).atStartOfDay(),
                yearMonth == null ? MAX_DATE_TIME : yearMonth.plusMonths(1).atDay(1).atStartOfDay(),
                pageRequest);

        // 메뉴 요약은 주문별로 조회하지 않고 한 번에 가져와 묶는다.
        Map<Long, List<OrderMenu>> menusByOrderId = orderPage.isEmpty() ? Map.of()
                : orderMenuRepository.findAllByOrderIds(
                                orderPage.getContent().stream().map(Order::getOrderId).toList())
                        .stream()
                        .collect(Collectors.groupingBy(orderMenu -> orderMenu.getOrder().getOrderId()));

        List<OrderListDto> orders = orderPage.getContent().stream()
                .map(order -> {
                    List<OrderMenu> menus = menusByOrderId.getOrDefault(order.getOrderId(), List.of());
                    return OrderListDto.builder()
                            .orderId(order.getOrderId())
                            .storeId(order.getStore().getStoreId())
                            .storeName(order.getStoreName())
                            .storeImage(order.getStore().getStoreImage())
                            .createdAt(order.getCreatedAt())
                            .orderStatus(order.getOrderStatus())
                            .fulfillmentType(order.getFulfillmentType())
                            .firstMenuName(menus.isEmpty() ? null : menus.get(0).getMenuName())
                            .menuCount(menus.size())
                            .totalPrice(order.getTotalPrice())
                            .pointAmount(order.getPointAmount())
                            .build();
                })
                .toList();

        return OrderGetRes.builder()
                .orders(orders)
                .page(pageNo)
                .size(constComment.needForViewCount)
                .totalElements(orderPage.getTotalElements())
                .totalPages(orderPage.getTotalPages())
                .hasNext(orderPage.hasNext())
                .build();
    }

    // 본인의 주문 하나를 메뉴·옵션과 함께 조회한다. 남의 주문은 존재 여부를 숨기려고 ORDER_NOT_FOUND로 응답한다.
    @Transactional(readOnly = true)
    public OrderDetailGetRes getOrderDetail(Long orderId, JwtUserDetails jwtUserDetails) {
        if (jwtUserDetails == null) {
            throw new BusinessException(ErrorCode.LOGIN_REQUIRED);
        }

        Order order = orderRepository.findByOrderIdAndUserId(orderId, jwtUserDetails.getUserId())
                .orElseThrow(() -> new BusinessException(ErrorCode.ORDER_NOT_FOUND));

        return toOrderDetail(order);
    }

    // 사장이 자기 가게에 들어온 주문 하나를 조회한다. 남의 가게 주문은 ORDER_NOT_FOUND로 응답한다.
    @Transactional(readOnly = true)
    public OrderDetailGetRes getStoreOrderDetail(Long orderId, JwtUserDetails jwtUserDetails) {
        if (jwtUserDetails == null) {
            throw new BusinessException(ErrorCode.LOGIN_REQUIRED);
        }

        Order order = orderRepository.findById(orderId)
                .filter(found -> found.getStore().getUser().getUserId().equals(jwtUserDetails.getUserId()))
                .orElseThrow(() -> new BusinessException(ErrorCode.ORDER_NOT_FOUND));

        return toOrderDetail(order);
    }

    // 사장이 자기 가게의 주문 목록을 최신순으로 조회한다. 결제가 완료된 주문만 보이며, 주문 상태로 거를 수 있다.
    // 가게는 요청 값이 아니라 로그인한 사용자(사장 한 명당 가게 하나)로 찾는다. 가게가 없으면 STORE_NOT_FOUND다.
    @Transactional(readOnly = true)
    public OrderStoreGetRes getStoreOrders(OrderStoreGetReq req, JwtUserDetails jwtUserDetails) {
        if (jwtUserDetails == null) {
            throw new BusinessException(ErrorCode.LOGIN_REQUIRED);
        }
        Long storeId = storeRepository.findByUser_UserId(jwtUserDetails.getUserId())
                .orElseThrow(() -> new BusinessException(ErrorCode.STORE_NOT_FOUND))
                .getStoreId();

        int pageNo = req.getPage() == null ? constComment.startIndex : req.getPage();
        if (pageNo < constComment.startIndex) {
            throw new BusinessException(ErrorCode.INVALID_ORDER_REQUEST);
        }
        // 상태를 여러 개 보낼 수 있다. 없으면 전체
        List<EnumOrderStatus> statuses = req.getOrderStatus() == null ? List.of()
                : req.getOrderStatus().stream()
                        .map(this::toOrderStatus)
                        .filter(Objects::nonNull)
                        .toList();
        if (statuses.isEmpty()) {
            statuses = List.of(EnumOrderStatus.values());
        }
        // 날짜는 시작일과 종료일을 모두 포함한다.
        if (req.getStartDate() != null && req.getEndDate() != null && req.getStartDate().isAfter(req.getEndDate())) {
            throw new BusinessException(ErrorCode.INVALID_ORDER_REQUEST);
        }
        LocalDateTime from = req.getStartDate() == null ? MIN_DATE_TIME : req.getStartDate().atStartOfDay();
        LocalDateTime to = req.getEndDate() == null ? MAX_DATE_TIME : req.getEndDate().plusDays(1).atStartOfDay();

        // startIndex가 0이 아니어도 Spring Data의 페이지 번호는 0부터 시작한다.
        PageRequest pageRequest = PageRequest.of(pageNo - constComment.startIndex, constComment.needForViewCount,
                Sort.by(Sort.Direction.DESC, "createdAt").and(Sort.by(Sort.Direction.DESC, "orderId")));
        Page<Order> orderPage = orderRepository.findPageByStore(storeId, statuses, from, to,
                List.of(EnumPaymentStatus.COMPLETED, EnumPaymentStatus.REFUNDED), pageRequest);

        // 메뉴 요약은 주문별로 조회하지 않고 한 번에 가져와 묶는다.
        Map<Long, List<OrderMenu>> menusByOrderId = orderPage.isEmpty() ? Map.of()
                : orderMenuRepository.findAllByOrderIds(
                                orderPage.getContent().stream().map(Order::getOrderId).toList())
                        .stream()
                        .collect(Collectors.groupingBy(orderMenu -> orderMenu.getOrder().getOrderId()));

        Map<Long, Payment> paidByOrderId = findPaidPayments(
                orderPage.getContent().stream().map(Order::getOrderId).toList());

        List<OrderStoreListDto> orders = orderPage.getContent().stream()
                .map(order -> {
                    List<OrderMenu> menus = menusByOrderId.getOrDefault(order.getOrderId(), List.of());
                    Payment paid = paidByOrderId.get(order.getOrderId());
                    return OrderStoreListDto.builder()
                            .orderId(order.getOrderId())
                            .merchantPaymentId(paid == null ? null : paid.getMerchantPaymentId())
                            .canceledBy(order.getCanceledBy())
                            .cancelReason(order.getCancelReason())
                            .createdAt(order.getCreatedAt())
                            .orderStatus(order.getOrderStatus())
                            .fulfillmentType(order.getFulfillmentType())
                            .phone(order.getPhone())
                            .postcode(order.getAddress() == null ? null : order.getAddress().getPostcode())
                            .address(order.getAddress() == null ? null : order.getAddress().getAddress())
                            .addressDetail(order.getAddress() == null ? null : order.getAddress().getAddressDetail())
                            .firstMenuName(menus.isEmpty() ? null : menus.get(0).getMenuName())
                            .menuCount(menus.size())
                            .totalPrice(order.getTotalPrice())
                            .paymentAmount(order.getTotalPrice() - order.getPointAmount())
                            .build();
                })
                .toList();

        return OrderStoreGetRes.builder()
                .orders(orders)
                .page(pageNo)
                .size(constComment.needForViewCount)
                .totalElements(orderPage.getTotalElements())
                .totalPages(orderPage.getTotalPages())
                .hasNext(orderPage.hasNext())
                .build();
    }

    private YearMonth toYearMonth(String month) {
        if (isBlank(month)) {
            return null;
        }
        try {
            return YearMonth.parse(month);
        } catch (DateTimeParseException e) {
            throw new BusinessException(ErrorCode.INVALID_ORDER_REQUEST);
        }
    }

    // 주문별로 결제가 된(완료 또는 환불) 건. 결제 전 주문은 담기지 않는다.
    private Map<Long, Payment> findPaidPayments(List<Long> orderIds) {
        if (orderIds.isEmpty()) {
            return Map.of();
        }
        return orderRepository.findPayments(orderIds,
                        List.of(EnumPaymentStatus.COMPLETED, EnumPaymentStatus.REFUNDED))
                .stream()
                .collect(Collectors.toMap(payment -> payment.getOrder().getOrderId(), payment -> payment,
                        (first, second) -> first));
    }

    // 취소한 주문의 환불 정보. 취소하지 않은 주문은 null이다.
    private OrderRefundDto toRefundInfo(Order order) {
        if (!EnumOrderStatus.CANCELED.equals(order.getOrderStatus())) {
            return null;
        }
        return OrderRefundDto.builder()
                .refundAmount(orderRepository.sumPaymentAmount(order.getOrderId(), EnumPaymentStatus.REFUNDED))
                .returnedPointAmount(order.getPointAmount())
                .build();
    }

    // 한글 라벨("주문접수" 등)을 주문 상태로 바꾼다. 비어 있으면 전체 조회이므로 null이다.
    private EnumOrderStatus toOrderStatus(String label) {
        if (isBlank(label)) {
            return null;
        }
        for (EnumOrderStatus status : EnumOrderStatus.values()) {
            if (status.getValue().equals(label)) {
                return status;
            }
        }
        throw new BusinessException(ErrorCode.INVALID_ORDER_REQUEST);
    }

    private OrderDetailGetRes toOrderDetail(Order order) {
        List<OrderMenu> orderMenus = orderMenuRepository.findAllByOrderIds(List.of(order.getOrderId()));

        // 옵션과 메뉴 이미지는 메뉴마다 조회하지 않고 한 번에 가져온다.
        Map<Long, List<OrderOption>> optionsByOmId = orderMenus.isEmpty() ? Map.of()
                : orderOptionRepository.findAllByOrderMenuIds(orderMenus.stream().map(OrderMenu::getOmId).toList())
                        .stream()
                        .collect(Collectors.groupingBy(option -> option.getOrderMenu().getOmId()));
        // 메뉴가 hard delete되어 없으면 이미지는 null이다.
        Map<Long, String> imageByMenuId = new HashMap<>();
        menuRepository.findAllById(orderMenus.stream().map(OrderMenu::getMenuId).distinct().toList())
                .forEach(menu -> imageByMenuId.put(menu.getMenuId(), menu.getMenuImage()));

        List<OrderMenuDto> menus = orderMenus.stream()
                .map(orderMenu -> OrderMenuDto.builder()
                        .menuId(orderMenu.getMenuId())
                        .menuName(orderMenu.getMenuName())
                        .menuImage(imageByMenuId.get(orderMenu.getMenuId()))
                        .menuAmount(orderMenu.getMenuAmount())
                        .basePrice(orderMenu.getBasePrice())
                        .lineTotalPrice(orderMenu.getLineTotalPrice())
                        .options(optionsByOmId.getOrDefault(orderMenu.getOmId(), List.of()).stream()
                                .map(option -> OrderOptionDto.builder()
                                        .optionGroupName(option.getOptionGroupName())
                                        .optionName(option.getOptionName())
                                        .optionPrice(option.getOptionPrice())
                                        .build())
                                .toList())
                        .build())
                .toList();

        Address address = order.getAddress();
        Payment paid = findPaidPayments(List.of(order.getOrderId())).get(order.getOrderId());
        return OrderDetailGetRes.builder()
                .storeImage(order.getStore().getStoreImage())
                .merchantPaymentId(paid == null ? null : paid.getMerchantPaymentId())
                .paidAt(paid == null ? null : paid.getPaidAt())
                .orderId(order.getOrderId())
                .storeId(order.getStore().getStoreId())
                .storeName(order.getStoreName())
                .storePhone(order.getStore().getStorePhone())
                .refund(toRefundInfo(order))
                .createdAt(order.getCreatedAt())
                .orderStatus(order.getOrderStatus())
                .fulfillmentType(order.getFulfillmentType())
                .phone(order.getPhone())
                .postcode(address == null ? null : address.getPostcode())
                .address(address == null ? null : address.getAddress())
                .addressDetail(address == null ? null : address.getAddressDetail())
                .storeRequest(order.getStoreRequest())
                .riderRequest(order.getRiderRequest())
                .pickupTime(order.getPickupTime())
                .acceptedAt(order.getAcceptedAt())
                .estimatedAt(order.getEstimatedAt())
                .completedAt(order.getCompletedAt())
                .canceledAt(order.getCanceledAt())
                .canceledBy(order.getCanceledBy())
                .cancelReason(order.getCancelReason())
                .menus(menus)
                .menuTotalPrice(order.getTotalPrice() - order.getExtraFee())
                .extraFee(order.getExtraFee())
                .totalPrice(order.getTotalPrice())
                .pointAmount(order.getPointAmount())
                .paymentAmount(order.getTotalPrice() - order.getPointAmount())
                .build();
    }

    // 유저가 본인 주문을 취소한다. 주문접수 상태에서만 가능하다.
    // 남의 주문은 존재 여부를 숨기려고 ORDER_NOT_FOUND로 응답한다.
    @Transactional
    public OrderPatchRes cancelOrder(Long orderId, OrderCancelPatchReq req, JwtUserDetails jwtUserDetails) {
        if (jwtUserDetails == null) {
            throw new BusinessException(ErrorCode.LOGIN_REQUIRED);
        }

        Order order = orderRepository.findByIdForUpdate(orderId)
                // 아래의 found는 조회된 주문 객체다
                .filter(found -> found.getUser().getUserId().equals(jwtUserDetails.getUserId()))
                .orElseThrow(() -> new BusinessException(ErrorCode.ORDER_NOT_FOUND));

        OrderPatchRes res = changeOrderStatus(order, EnumOrderStatus.CANCELED);
        order.recordCancel(EnumCanceledBy.USER, req == null ? null : req.getCancelReason());

        // 결제 전 주문은 사장이 신규 주문 알림을 받은 적이 없으므로 결제가 완료된 주문만 알린다.
        if (orderRepository.existsPaymentByOrderIdAndStatus(orderId, EnumPaymentStatus.COMPLETED)
                || orderRepository.existsPaymentByOrderIdAndStatus(orderId, EnumPaymentStatus.REFUNDED)) {
            publishSse(EnumUserRole.OWNER, SseEventType.ORDER_CANCELLED, order);
        }
        return res;
    }

    // 사장이 자기 가게 주문을 조리중·완료로 바꾼다. 남의 가게 주문은 ORDER_NOT_FOUND로 응답한다.
    @Transactional
    public OrderPatchRes patchOrderStatus(Long orderId, OrderPatchReq req, JwtUserDetails jwtUserDetails) {
        if (jwtUserDetails == null) {
            throw new BusinessException(ErrorCode.LOGIN_REQUIRED);
        }
        // 취소는 유저만 할 수 있다.
//        if (!EnumUserRole.OWNER.equals(jwtUserDetails.getRole())
//                || EnumOrderStatus.CANCELED.equals(req.getOrderStatus())) {
//            throw new BusinessException(ErrorCode.ACCESS_DENIED);
//        }

        Order order = orderRepository.findByIdForUpdate(orderId)
                .filter(found -> found.getStore().getUser().getUserId().equals(jwtUserDetails.getUserId()))
                .orElseThrow(() -> new BusinessException(ErrorCode.ORDER_NOT_FOUND));

        OrderPatchRes res = changeOrderStatus(order, req.getOrderStatus());
        if (EnumOrderStatus.CANCELED.equals(order.getOrderStatus())) {
            order.recordCancel(EnumCanceledBy.OWNER, req.getCancelReason());
        }
        if (EnumOrderStatus.PREPARING.equals(order.getOrderStatus()) && req.getEstimatedMinutes() != null) {
            order.changeEstimatedAt(order.getAcceptedAt().plusMinutes(req.getEstimatedMinutes()));
        }

        // 사장이 바꾼 상태를 유저에게 알린다. 거절과 취소는 같은 ORDER_CANCELLED를 쓴다.
        SseEventType eventType = switch (order.getOrderStatus()) {
            case PREPARING -> SseEventType.ORDER_ACCEPTED;
            case COMPLETED -> SseEventType.ORDER_COMPLETED;
            case CANCELED -> SseEventType.ORDER_CANCELLED;
            case DELIVERING -> SseEventType.ORDER_DELIVERING;
            case PENDING -> null;
        };
        if (eventType != null) {
            publishSse(EnumUserRole.USER, eventType, order);
        }
        return res;
    }

    // SSE로 보낼 주문 요약을 만든다. 호출 시점의 주문 상태를 담으며, 트랜잭션 안에서 호출해야 한다.
    public SseNotificationDto toSseNotification(Order order) {
        List<OrderMenu> menus = orderMenuRepository.findAllByOrderIds(List.of(order.getOrderId()));
        return SseNotificationDto.builder()
                .storeId(order.getStore().getStoreId())
                .userId(order.getUser().getUserId())
                .orderId(order.getOrderId())
                .orderStatus(order.getOrderStatus())
                .totalPrice(order.getTotalPrice())
                .firstMenuName(menus.isEmpty() ? null : menus.get(0).getMenuName())
                .menuCount(menus.size())
                .createdAt(order.getCreatedAt())
                .canceledBy(order.getCanceledBy())
                .cancelReason(order.getCancelReason())
                .build();
    }

    // 커밋 후 전송되도록 이벤트로 발행한다. (SseOrderEventListener가 AFTER_COMMIT에 처리)
    private void publishSse(EnumUserRole recipientType, SseEventType eventType, Order order) {
        eventPublisher.publishEvent(new SseOrderEvent(recipientType, eventType, toSseNotification(order)));
    }

    private OrderPatchRes changeOrderStatus(Order order, EnumOrderStatus next) {
        if (!order.canChangeStatusTo(next)) {
            throw new BusinessException(ErrorCode.INVALID_ORDER_STATUS_CHANGE);
        }
        order.changeStatus(next);
        // 유저 취소와 사장 거절 모두 여기를 지난다. 결제 실패로 이미 돌려준 포인트는 다시 주지 않는다.
        if (EnumOrderStatus.CANCELED.equals(next)) {
            // 환불하면 결제 상태가 바뀌므로 포인트를 먼저 돌려준다.
            if (isPointHeld(order.getOrderId())) {
                returnPoint(order);
            }
            // 환불에 실패하면 예외가 나서 취소 전체가 되돌아간다.
            payPayRefundService.refundCompletedPayments(order.getOrderId());
        }

        return OrderPatchRes.builder()
                .orderId(order.getOrderId())
                .orderStatus(order.getOrderStatus())
                .build();
    }

    // 주문의 사용 포인트가 차감된 상태인지 확인한다.
    // 결제를 시작하지 않았거나, 대기·완료 상태의 결제가 있으면 차감된 상태다. 모든 결제가 실패·취소되면 돌려준 상태다.
    public boolean isPointHeld(Long orderId) {
        return !orderRepository.existsPaymentByOrderId(orderId)
                || orderRepository.existsPaymentByOrderIdAndStatus(orderId, EnumPaymentStatus.READY)
                || orderRepository.existsPaymentByOrderIdAndStatus(orderId, EnumPaymentStatus.COMPLETED);
    }

    // 트랜잭션 안에서 호출해야 한다.
    public void holdPoint(Order order) {
        if (order.getPointAmount() > 0
                && orderRepository.deductPoint(order.getUser().getUserId(), order.getPointAmount()) == 0) {
            throw new BusinessException(ErrorCode.POINT_NOT_ENOUGH);
        }
    }

    // 트랜잭션 안에서 호출해야 한다.
    public void returnPoint(Order order) {
        if (order.getPointAmount() > 0) {
            orderRepository.refundPoint(order.getUser().getUserId(), order.getPointAmount());
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    // 검증과 계산을 마친 장바구니 항목 (컨트롤러 밖 중간 과정 객체)
    private record OrderLine(Cart cart, int lineTotalPrice) {
    }
}

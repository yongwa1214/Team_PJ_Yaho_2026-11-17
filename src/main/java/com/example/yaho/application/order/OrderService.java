package com.example.yaho.application.order;

import com.example.yaho.application.cart.CartRepository;
import com.example.yaho.application.menu.MenuRepository;
import com.example.yaho.application.order.model.OrderDetailGetRes;
import com.example.yaho.application.order.model.OrderGetRes;
import com.example.yaho.application.order.model.OrderListDto;
import com.example.yaho.application.order.model.OrderMenuDto;
import com.example.yaho.application.order.model.OrderOptionDto;
import com.example.yaho.application.order.model.OrderPatchReq;
import com.example.yaho.application.order.model.OrderPatchRes;
import com.example.yaho.application.order.model.OrderPostReq;
import com.example.yaho.application.order.model.OrderPostRes;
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

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderMenuRepository orderMenuRepository;
    private final OrderOptionRepository orderOptionRepository;
    private final CartRepository cartRepository;
    private final MenuRepository menuRepository;
    private final UserRepository userRepository;
    private final StoreRepository storeRepository;
    private final ConstComment constComment;
    private final ApplicationEventPublisher eventPublisher;

    // 로그인 사용자의 장바구니로 주문을 생성한다. 금액은 DB의 현재 가격으로 서버에서 계산한다.
    // 결제 완료 전이므로 장바구니와 사용자 포인트는 건드리지 않는다.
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
        if (delivery && (isBlank(req.getPostcode()) || isBlank(req.getAddress()))) {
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
            int tax = menu.getTaxPrice();
            for (CartOption cartOption : cart.getOptions()) {
                MenuOption option = cartOption.getMenuOption();
                if (option.isDeleted() || !EnumMenuStatus.ON_SALE.equals(option.getStatus())) {
                    throw new BusinessException(ErrorCode.ORDER_MENU_UNAVAILABLE);
                }
                unitPrice += option.getOptionPrice();
                tax += option.getTaxPrice();
            }

            int menuTotalPrice = unitPrice * cart.getQuantity();
            menuSum += menuTotalPrice;
            // 세금은 수량·옵션을 반영한 합계로 저장한다.
            lines.add(new OrderLine(cart, menuTotalPrice, tax * cart.getQuantity()));
        }

        if (menuSum < store.getMinOrderPrice()) {
            throw new BusinessException(ErrorCode.MIN_ORDER_PRICE_NOT_MET);
        }

        int deliveryFee = delivery ? store.getDeliveryFee() : 0;
        int totalPrice = menuSum + deliveryFee;
        int pointAmount = req.getPointAmount() == null ? 0 : req.getPointAmount();
        int userPoint = user.getPoint() == null ? 0 : user.getPoint();
        if (pointAmount > userPoint) {
            throw new BusinessException(ErrorCode.POINT_NOT_ENOUGH);
        }
        if (pointAmount > totalPrice) {
            throw new BusinessException(ErrorCode.INVALID_ORDER_REQUEST);
        }

        Order order = orderRepository.save(Order.builder()
                .store(store)
                .user(user)
                .storeName(store.getStoreName())
                .totalPrice(totalPrice)
                .deliveryFee(deliveryFee)
                .fulfillmentType(req.getFulfillmentType())
                .phone(req.getPhone())
                .address(Address.builder()
                        .postcode(req.getPostcode())
                        .address(req.getAddress())
                        .addressDetail(req.getAddressDetail())
                        .build())
                .storeRequest(req.getStoreRequest())
                .pointAmount(pointAmount)
                .build());

        for (OrderLine line : lines) {
            Cart cart = line.cart();
            OrderMenu orderMenu = orderMenuRepository.save(OrderMenu.builder()
                    .order(order)
                    .menuId(cart.getMenu().getMenuId())
                    .menuName(cart.getMenu().getMenuName())
                    .menuAmount(cart.getQuantity())
                    .menuTotalPrice(line.menuTotalPrice())
                    .price(cart.getMenu().getPrice())
                    .taxPrice(line.taxPrice())
                    .build());
            orderOptionRepository.saveAll(cart.getOptions().stream()
                    .map(cartOption -> OrderOption.builder()
                            .orderMenu(orderMenu)
                            .moId(cartOption.getMenuOption().getMoId())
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
    public OrderGetRes getOrders(Integer page, JwtUserDetails jwtUserDetails) {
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
        Page<Order> orderPage = orderRepository.findPageByUserId(jwtUserDetails.getUserId(), pageRequest);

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
        EnumOrderStatus statusFilter = toOrderStatus(req.getOrderStatus());

        // startIndex가 0이 아니어도 Spring Data의 페이지 번호는 0부터 시작한다.
        PageRequest pageRequest = PageRequest.of(pageNo - constComment.startIndex, constComment.needForViewCount,
                Sort.by(Sort.Direction.DESC, "createdAt").and(Sort.by(Sort.Direction.DESC, "orderId")));
        Page<Order> orderPage = statusFilter == null
                ? orderRepository.findPageByStoreId(storeId, EnumPaymentStatus.COMPLETED, pageRequest)
                : orderRepository.findPageByStoreIdAndOrderStatus(
                        storeId, statusFilter, EnumPaymentStatus.COMPLETED, pageRequest);

        // 메뉴 요약은 주문별로 조회하지 않고 한 번에 가져와 묶는다.
        Map<Long, List<OrderMenu>> menusByOrderId = orderPage.isEmpty() ? Map.of()
                : orderMenuRepository.findAllByOrderIds(
                                orderPage.getContent().stream().map(Order::getOrderId).toList())
                        .stream()
                        .collect(Collectors.groupingBy(orderMenu -> orderMenu.getOrder().getOrderId()));

        List<OrderStoreListDto> orders = orderPage.getContent().stream()
                .map(order -> {
                    List<OrderMenu> menus = menusByOrderId.getOrDefault(order.getOrderId(), List.of());
                    return OrderStoreListDto.builder()
                            .orderId(order.getOrderId())
                            .createdAt(order.getCreatedAt())
                            .orderStatus(order.getOrderStatus())
                            .fulfillmentType(order.getFulfillmentType())
                            .phone(order.getPhone())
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
                        .price(orderMenu.getPrice())
                        .menuTotalPrice(orderMenu.getMenuTotalPrice())
                        .options(optionsByOmId.getOrDefault(orderMenu.getOmId(), List.of()).stream()
                                .map(option -> OrderOptionDto.builder()
                                        .optionName(option.getOptionName())
                                        .optionPrice(option.getOptionPrice())
                                        .build())
                                .toList())
                        .build())
                .toList();

        Address address = order.getAddress();
        return OrderDetailGetRes.builder()
                .orderId(order.getOrderId())
                .storeId(order.getStore().getStoreId())
                .storeName(order.getStoreName())
                .createdAt(order.getCreatedAt())
                .orderStatus(order.getOrderStatus())
                .fulfillmentType(order.getFulfillmentType())
                .phone(order.getPhone())
                .postcode(address == null ? null : address.getPostcode())
                .address(address == null ? null : address.getAddress())
                .addressDetail(address == null ? null : address.getAddressDetail())
                .storeRequest(order.getStoreRequest())
                .menus(menus)
                .menuTotalPrice(order.getTotalPrice() - order.getDeliveryFee())
                .deliveryFee(order.getDeliveryFee())
                .totalPrice(order.getTotalPrice())
                .pointAmount(order.getPointAmount())
                .paymentAmount(order.getTotalPrice() - order.getPointAmount())
                .build();
    }

    // 유저가 본인 주문을 취소한다. 주문접수 상태에서만 가능하다.
    // 남의 주문은 존재 여부를 숨기려고 ORDER_NOT_FOUND로 응답한다.
    @Transactional
    public OrderPatchRes cancelOrder(Long orderId, JwtUserDetails jwtUserDetails) {
        if (jwtUserDetails == null) {
            throw new BusinessException(ErrorCode.LOGIN_REQUIRED);
        }

        Order order = orderRepository.findByIdForUpdate(orderId)
                // 아래의 found는 조회된 주문 객체다
                .filter(found -> found.getUser().getUserId().equals(jwtUserDetails.getUserId()))
                .orElseThrow(() -> new BusinessException(ErrorCode.ORDER_NOT_FOUND));

        OrderPatchRes res = changeOrderStatus(order, EnumOrderStatus.CANCELED);

        // 결제 전 주문은 사장이 신규 주문 알림을 받은 적이 없으므로 결제가 완료된 주문만 알린다.
        if (orderRepository.existsPaymentByOrderIdAndStatus(orderId, EnumPaymentStatus.COMPLETED)) {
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

        // 사장이 바꾼 상태를 유저에게 알린다. 거절과 취소는 같은 ORDER_CANCELLED를 쓴다.
        SseEventType eventType = switch (order.getOrderStatus()) {
            case PREPARING -> SseEventType.ORDER_ACCEPTED;
            case COMPLETED -> SseEventType.ORDER_COMPLETED;
            case CANCELED -> SseEventType.ORDER_CANCELLED;
            case PENDING, DELIVERING -> null;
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

        return OrderPatchRes.builder()
                .orderId(order.getOrderId())
                .orderStatus(order.getOrderStatus())
                .build();
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    // 검증과 계산을 마친 장바구니 항목 (컨트롤러 밖 중간 과정 객체)
    private record OrderLine(Cart cart, int menuTotalPrice, int taxPrice) {
    }
}

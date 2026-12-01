
package com.example.yaho.application.cart;

import com.example.yaho.application.cart.model.CartGetRes;
import com.example.yaho.application.cart.model.CartOptionDto;
import com.example.yaho.application.cart.model.CartPostReq;
import com.example.yaho.application.cart.model.CartPutReq;
import com.example.yaho.application.menu.MenuOptionRepository;
import com.example.yaho.application.menu.MenuRepository;
import com.example.yaho.application.user.UserRepository;
import com.example.yaho.configuration.enumCode.model.user.EnumUserRole;
import com.example.yaho.configuration.exception.BusinessException;
import com.example.yaho.configuration.exception.ErrorCode;
import com.example.yaho.configuration.jwt.JwtUserDetails;
import com.example.yaho.entity.cart.Cart;
import com.example.yaho.entity.cart.CartOption;
import com.example.yaho.entity.menu.Menu;
import com.example.yaho.entity.menu.MenuOption;
import com.example.yaho.entity.store.Store;
import com.example.yaho.entity.user.Users;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CartService {

    private final CartRepository cartRepository;
    private final CartOptionRepository cartOptionRepository;
    private final MenuRepository menuRepository;
    private final MenuOptionRepository menuOptionRepository;
    private final UserRepository userRepository;

    // 장바구니 등록
    @Transactional
    public void saveCart(CartPostReq cartPostReq, JwtUserDetails jwtUserDetails) {

        if (jwtUserDetails == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }

        if (EnumUserRole.OWNER.equals(jwtUserDetails.getRole())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }

        Menu menu = menuRepository.findById(cartPostReq.getMenuId())
                .orElseThrow(() -> new IllegalArgumentException("메뉴를 찾을 수 없습니다."));

        Store store = menu.getMenuCategory().getStore();

        if (!store.getStoreId().equals(cartPostReq.getStoreId())) {
            throw new IllegalArgumentException("메뉴와 매장 정보가 일치하지 않습니다.");
        }

        Users user = userRepository.findById(jwtUserDetails.getUserId())
                .orElseThrow(() -> new IllegalArgumentException("사용자를 찾을 수 없습니다."));

        boolean hasCartForDifferentStore = cartRepository
                .existsByUser_UserIdAndStore_StoreIdNot(
                        user.getUserId(), cartPostReq.getStoreId());

        if (hasCartForDifferentStore) {
            throw new IllegalArgumentException("다른 매장의 장바구니가 이미 존재합니다.");
        }

        List<MenuOption> menuOptions = List.of();

        if (cartPostReq.getOptions() != null && !cartPostReq.getOptions().isEmpty()) {

            if (cartPostReq.getOptions().stream().anyMatch(optionId -> optionId == null)) {
                throw new BusinessException(ErrorCode.INVALID_MENU_OPTION);
            }

            List<Long> optionIds = cartPostReq.getOptions().stream()
                    .map(optionId -> optionId.longValue())
                    .toList();

            menuOptions = menuOptionRepository.findAllById(optionIds);

            if (menuOptions.size() != optionIds.size()
                    || menuOptions.stream().anyMatch(
                    option -> !option.getMenuId().equals(menu.getMenuId()))) {
                throw new BusinessException(ErrorCode.INVALID_MENU_OPTION);
            }
        }

        Cart cart = Cart.builder()
                .user(user)
                .store(store)
                .menu(menu)
                .quantity(cartPostReq.getQuantity())
                .build();

        Cart savedCart = cartRepository.save(cart);

        if (menuOptions.isEmpty()) {
            return;
        }

        List<CartOption> cartOptions = menuOptions.stream()
                .map(menuOption -> CartOption.builder()
                        .cart(savedCart)
                        .menuOption(menuOption)
                        .build())
                .collect(Collectors.toList());

        cartOptionRepository.saveAll(cartOptions);
    }

    // 내 장바구니 조회
    @Transactional(readOnly = true)
    public List<CartGetRes> findCart(JwtUserDetails jwtUserDetails) {

        if (jwtUserDetails == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }

        return cartRepository.findAllWithOptions(jwtUserDetails.getUserId()).stream()
                .map(cart -> {

                    List<CartOptionDto> options =
                            cart.getOptions().stream()
                                    .map(option -> CartOptionDto.builder()
                                            .optionId(option.getMenuOption().getMoId())
                                            .optionName(option.getMenuOption().getOptionName())
                                            .optionPrice(option.getMenuOption().getOptionPrice())
                                            .build())
                                    .collect(Collectors.toList());

                    return CartGetRes.builder()
                            .cartId(cart.getCartId())
                            .menuId(cart.getMenu().getMenuId())
                            .menuName(cart.getMenu().getMenuName())
                            .menuImage(cart.getMenu().getMenuImage())
                            .price(cart.getMenu().getPrice())
                            .quantity(cart.getQuantity())
                            .options(options)
                            .build();
                })
                .collect(Collectors.toList());
    }

    // 장바구니 수량 수정
    @Transactional
    public void updateCart(CartPutReq req, Long userId) {

        Cart cart = cartRepository.findByCartIdAndUserId(req.getCartId(), userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.CART_ITEM_NOT_FOUND));

        cart.changeQuantity(req.getQuantity());
    }

    // 장바구니 전체 삭제
    @Transactional
    public void deleteAllCart(Long userId) {

        List<Cart> carts = cartRepository.findAllByUserId(userId);
        cartRepository.deleteAll(carts);
    }

    // 장바구니 개별 삭제
    @Transactional
    public void deleteCart(Long cartId, Long userId) {

        Cart cart = cartRepository.findByCartIdAndUserId(cartId, userId)
                .orElseThrow(() -> new IllegalArgumentException("장바구니 항목을 찾을 수 없습니다."));

        cartRepository.delete(cart);
    }
}

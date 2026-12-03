package com.example.yaho.application.cart;

import com.example.yaho.application.cart.model.CartGetRes;
import com.example.yaho.application.cart.model.CartOptionDto;
import com.example.yaho.application.cart.model.CartPostReq;
import com.example.yaho.application.cart.model.CartPutReq;
import com.example.yaho.application.menu.MenuOptionRepository;
import com.example.yaho.application.menu.MenuRepository;
import com.example.yaho.application.user.UserRepository;
import com.example.yaho.configuration.enumCode.model.menu.EnumMenuStatus;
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
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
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


    @Transactional
    public void saveCart(CartPostReq cartPostReq, JwtUserDetails jwtUserDetails) {
        if (EnumUserRole.OWNER.equals(jwtUserDetails.getRole())) {
            return;
        }

        Menu menu = menuRepository.findById(cartPostReq.getMenuId())
                .filter(found -> !found.isDeleted())
                .orElseThrow(() -> new IllegalArgumentException("메뉴를 찾을 수 없습니다."));
        if (!EnumMenuStatus.ON_SALE.equals(menu.getStatus())) {
            throw new IllegalArgumentException("판매중인 메뉴만 장바구니에 담을 수 있습니다.");
        }
        Store store = menu.getStore();
        if (!store.getStoreId().equals(cartPostReq.getStoreId())) {
            throw new IllegalArgumentException("메뉴와 매장 정보가 일치하지 않습니다.");
        }

        Users user = userRepository.findById(jwtUserDetails.getUserId())
                .orElseThrow(() -> new IllegalArgumentException("사용자를 찾을 수 없습니다."));

        boolean hasCartForDifferentStore = cartRepository
                .existsByUser_UserIdAndStore_StoreIdNot(user.getUserId(), cartPostReq.getStoreId());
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
                    || menuOptions.stream().anyMatch(option -> option.isDeleted()
                            || !option.getMenuId().equals(menu.getMenuId()))) {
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


    @Transactional(readOnly = true)
    public List<CartGetRes> findCart(JwtUserDetails jwtUserDetails) {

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
                            .status(cart.getMenu().getStatus())
                            .options(options)
                            .build();
                })
                .collect(Collectors.toList());
    }



    @Transactional
    public void updateCart(CartPutReq req, Long userId) {

        Cart cart = cartRepository.findByCartIdAndUserId(req.getCartId(), userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.CART_ITEM_NOT_FOUND));
        cart.changeQuantity(req.getQuantity());
    }


    // 메뉴가 삭제되거나 숨김 처리되면 해당 메뉴를 담은 장바구니 항목을 옵션과 함께 완전 삭제한다.
    @Transactional
    public void deleteCartsByMenuIds(Collection<Long> menuIds) {
        if (menuIds.isEmpty()) {
            return;
        }
        cartRepository.deleteAll(cartRepository.findAllByMenuIds(menuIds));
    }

    // 옵션이 삭제되면 해당 옵션을 담은 장바구니 항목을 완전 삭제한다.
    @Transactional
    public void deleteCartsByMenuOptionIds(Collection<Long> menuOptionIds) {
        if (menuOptionIds.isEmpty()) {
            return;
        }
        cartRepository.deleteAll(cartRepository.findAllByMenuOptionIds(menuOptionIds));
    }


    @Transactional
    public void deleteAllCart(Long userId) {
        List<Cart> carts = cartRepository.findAllByUserId(userId);
        cartRepository.deleteAll(carts);
    }


    @Transactional
    public void deleteCart(Long cartId, Long userId) {
        Cart cart = cartRepository.findByCartIdAndUserId(cartId, userId)
                .orElseThrow(() -> new IllegalArgumentException("장바구니 항목을 찾을 수 없습니다."));
        cartRepository.delete(cart);
    }
}

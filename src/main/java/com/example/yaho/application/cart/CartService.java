package com.example.yaho.application.cart;

import com.example.yaho.application.cart.model.CartGetRes;
import com.example.yaho.application.cart.model.CartOptionDto;
import com.example.yaho.application.cart.model.CartPostReq;
import com.example.yaho.application.menu.MenuOptionRepository;
import com.example.yaho.application.menu.MenuRepository;
import com.example.yaho.application.store.StoreRepository;
import com.example.yaho.application.account.AccountRepository;
import com.example.yaho.entity.cart.Cart;
import com.example.yaho.entity.cart.CartOption;
import com.example.yaho.entity.menu.Menu;
import com.example.yaho.entity.menu.MenuOption;
import com.example.yaho.entity.store.Store;
import com.example.yaho.entity.user.Users;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CartService {

    private final CartRepository cartRepository;
    private final CartOptionRepository cartOptionRepository;
    private final MenuRepository menuRepository;
    private final MenuOptionRepository menuOptionRepository;
    private final StoreRepository storeRepository;
    private final AccountRepository accountRepository;


    @Transactional
    public void saveCart(CartPostReq cartPostReq, Long userId) {
        if (cartPostReq.getQuantity() == null || cartPostReq.getQuantity() < 1) {
            throw new IllegalArgumentException("수량은 1 이상이어야 합니다.");
        }

        Menu menu = menuRepository.findById(cartPostReq.getMenuId())
                .orElseThrow(() -> new IllegalArgumentException("메뉴를 찾을 수 없습니다."));
        Store store = storeRepository.findById(cartPostReq.getStoreId())
                .orElseThrow(() -> new IllegalArgumentException("매장을 찾을 수 없습니다."));
        Users user = accountRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("사용자를 찾을 수 없습니다."));

        if (!menu.getStore().getStoreId().equals(store.getStoreId())) {
            throw new IllegalArgumentException("메뉴와 매장 정보가 일치하지 않습니다.");
        }

        Cart cart = Cart.builder()
                .user(user)
                .store(store)
                .menu(menu)
                .quantity(cartPostReq.getQuantity())
                .build();

        Cart savedCart = cartRepository.save(cart);

        if (cartPostReq.getOptions() == null || cartPostReq.getOptions().isEmpty()) {
            return;
        }

        List<Long> optionIds = cartPostReq.getOptions().stream()
                .map(optionId -> {
                    if (optionId == null) {
                        throw new IllegalArgumentException("옵션 ID는 비어 있을 수 없습니다.");
                    }
                    return optionId.longValue();
                })
                .collect(Collectors.toList());
        List<MenuOption> menuOptions = menuOptionRepository.findAllById(optionIds);

        if (menuOptions.size() != optionIds.size()
                || menuOptions.stream().anyMatch(option -> !option.getMenuId().equals(menu.getMenuId()))) {
            throw new IllegalArgumentException("메뉴에 속하지 않는 옵션이 포함되어 있습니다.");
        }

        List<CartOption> cartOptions = menuOptions.stream()
                .map(menuOption -> CartOption.builder()
                        .cart(savedCart)
                        .menuOption(menuOption)
                        .build())
                .collect(Collectors.toList());
        cartOptionRepository.saveAll(cartOptions);
    }


    public List<CartGetRes> findCart(Long userId) {

        return cartRepository.findAllByUserId(userId).stream()
                .map(cart -> {
                    List<CartOptionDto> options =
                            cartOptionRepository.findAllByCartId(cart.getCartId()).stream()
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



    public void updateCart(Long cartId, Integer quantity, Long userId) {
        if (quantity == null || quantity < 1) {
            throw new IllegalArgumentException("수량은 1 이상이어야 합니다.");
        }

        Cart cart = cartRepository.findByCartIdAndUserId(cartId, userId)
                .orElseThrow(() -> new IllegalArgumentException("장바구니 항목을 찾을 수 없습니다."));
        cart.updateQuantity(quantity);
    }


    public void deleteAllCart(Long userId) {
        List<Cart> carts = cartRepository.findAllByUserId(userId);
        carts.forEach(cart -> cartOptionRepository.deleteAll(
                cartOptionRepository.findAllByCartId(cart.getCartId())
        ));
        cartRepository.deleteAll(carts);
    }


    public void deleteCart(Long cartId, Long userId) {
        Cart cart = cartRepository.findByCartIdAndUserId(cartId, userId)
                .orElseThrow(() -> new IllegalArgumentException("장바구니 항목을 찾을 수 없습니다."));
        cartOptionRepository.deleteAll(cartOptionRepository.findAllByCartId(cartId));
        cartRepository.delete(cart);
    }
}

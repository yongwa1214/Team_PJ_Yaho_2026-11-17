package com.example.yaho.application.menu;

import com.example.yaho.application.menu.model.MenuOptionsResponse;
import com.example.yaho.application.menu.model.StoreMenusResponse;
import com.example.yaho.application.store.StoreRepository;
import com.example.yaho.configuration.exception.BusinessException;
import com.example.yaho.configuration.exception.ErrorCode;
import com.example.yaho.entity.menu.Menu;
import com.example.yaho.entity.menu.MenuOption;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MenuService {
    private final MenuRepository menuRepository;
    private final MenuOptionRepository menuOptionRepository;
    private final StoreRepository storeRepository;

    @Transactional(readOnly = true)
    public StoreMenusResponse getStoreMenus(Long storeId) {
        if (!storeRepository.existsById(storeId)) {
            throw new BusinessException(ErrorCode.STORE_NOT_FOUND);
        }

        List<StoreMenusResponse.MenuSummary> menus = menuRepository.findVisibleAndAvailableByStoreId(storeId)
                .stream()
                .map(menu -> new StoreMenusResponse.MenuSummary(
                        menu.getMenuId(),
                        menu.getMenuName(),
                        menu.getMenuDescription(),
                        menu.getPrice(),
                        menu.getTaxPrice(),
                        menu.getMenuImage()
                ))
                .toList();

        return new StoreMenusResponse(storeId, menus);
    }

    @Transactional(readOnly = true)
    public MenuOptionsResponse getMenuOptions(Long menuId) {
        Menu menu = menuRepository.findVisibleAndAvailableByMenuId(menuId)
                .orElseThrow(() -> new BusinessException(ErrorCode.MENU_NOT_FOUND));

        List<MenuOption> options = menuOptionRepository.findAllWithParentByMenuId(menuId);
        Map<Long, List<MenuOption>> childrenByParentId = options.stream()
                .filter(option -> option.getParent() != null)
                .collect(Collectors.groupingBy(option -> option.getParent().getMoId()));

        List<MenuOptionsResponse.MenuOptionItem> roots = options.stream()
                .filter(option -> option.getParent() == null)
                .sorted(Comparator.comparing(MenuOption::getMoId))
                .map(option -> new MenuOptionsResponse.MenuOptionItem(
                        option.getMoId(),
                        option.getOptionName(),
                        option.getOptionPrice(),
                        option.getTaxPrice(),
                        option.getIsRequired(),
                        childrenByParentId.getOrDefault(option.getMoId(), List.of()).stream()
                                .sorted(Comparator.comparing(MenuOption::getMoId))
                                .map(child -> new MenuOptionsResponse.MenuOptionChild(
                                        child.getMoId(),
                                        child.getOptionName(),
                                        child.getOptionPrice(),
                                        child.getTaxPrice(),
                                        child.getIsRequired()
                                ))
                                .toList()
                ))
                .toList();

        return new MenuOptionsResponse(
                menu.getMenuId(),
                menu.getMenuName(),
                menu.getMenuDescription(),
                menu.getPrice(),
                menu.getTaxPrice(),
                menu.getMenuImage(),
                menu.isSoldOut(),
                roots
        );
    }
}

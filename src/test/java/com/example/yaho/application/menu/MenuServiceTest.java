package com.example.yaho.application.menu;

import com.example.yaho.application.store.StoreRepository;
import com.example.yaho.configuration.exception.BusinessException;
import com.example.yaho.configuration.exception.ErrorCode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class MenuServiceTest {

    private MenuRepository menuRepository;
    private MenuOptionRepository menuOptionRepository;
    private StoreRepository storeRepository;
    private MenuService menuService;

    @BeforeEach
    void setUp() {
        menuRepository = mock(MenuRepository.class);
        menuOptionRepository = mock(MenuOptionRepository.class);
        storeRepository = mock(StoreRepository.class);
        menuService = new MenuService(menuRepository, menuOptionRepository, storeRepository);
    }

    @Test
    void storeMenuListDoesNotReturnHiddenOrSoldOutMenus() {
        when(storeRepository.existsById(1L)).thenReturn(true);
        when(menuRepository.findVisibleAndAvailableByStoreId(1L)).thenReturn(List.of());

        var response = menuService.getStoreMenus(1L);

        assertEquals(1L, response.storeId());
        assertEquals(List.of(), response.menus());
        verify(menuRepository).findVisibleAndAvailableByStoreId(1L);
    }

    @Test
    void optionsLookupTreatsHiddenOrSoldOutMenusAsNotFound() {
        when(menuRepository.findVisibleAndAvailableByMenuId(10L)).thenReturn(Optional.empty());

        BusinessException exception = assertThrows(
                BusinessException.class,
                () -> menuService.getMenuOptions(10L)
        );

        assertEquals(ErrorCode.MENU_NOT_FOUND, exception.getErrorCode());
        verify(menuOptionRepository, never()).findAllWithParentByMenuId(10L);
    }
}

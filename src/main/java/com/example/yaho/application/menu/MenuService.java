package com.example.yaho.application.menu;

import com.example.yaho.application.menu.model.MenuOptionsResponse;
import com.example.yaho.application.menu.model.MenuManageRequest;
import com.example.yaho.application.menu.model.CategorySummary;
import com.example.yaho.application.menu.model.MenuSummary;
import com.example.yaho.application.menu.model.MenuOptionItem;
import com.example.yaho.application.menu.model.MenuOptionChild;
import com.example.yaho.application.menu.model.MenuCategoryRequest;
import com.example.yaho.application.menu.model.MenuCategoryItemRequest;
import com.example.yaho.application.menu.model.MenuOptionsCreateRequest;
import com.example.yaho.application.menu.model.MenuOptionChildRequest;
import com.example.yaho.application.menu.model.StoreMenusResponse;
import com.example.yaho.application.store.StoreRepository;
import com.example.yaho.configuration.exception.BusinessException;
import com.example.yaho.configuration.exception.ErrorCode;
import com.example.yaho.configuration.enumCode.model.user.EnumUserRole;
import com.example.yaho.configuration.jwt.JwtUserDetails;
import com.example.yaho.configuration.constants.ConstFile;
import com.example.yaho.configuration.util.ImgUploadManager;
import com.example.yaho.entity.menu.Menu;
import com.example.yaho.entity.menu.MenuCategory;
import com.example.yaho.entity.menu.MenuOption;
import com.example.yaho.entity.store.Store;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MenuService {
    private final MenuRepository menuRepository;
    private final MenuCategoryRepository menuCategoryRepository;
    private final MenuOptionRepository menuOptionRepository;
    private final StoreRepository storeRepository;
    private final ImgUploadManager imgUploadManager;
    private final ConstFile constFile;

    // GET
    @Transactional(readOnly = true)
    public StoreMenusResponse getUserStoreMenus(Long storeId) {
        return getStoreMenus(storeId, false);
    }

    @Transactional(readOnly = true)
    public StoreMenusResponse getOwnerStoreMenus(Long storeId, JwtUserDetails user) {
        verifyStoreOwner(storeId, user);
        return getStoreMenus(storeId, true);
    }

    @Transactional(readOnly = true)
    public MenuOptionsResponse getUserMenuOptions(Long menuId) {
        Menu menu = menuRepository.findVisibleByMenuId(menuId)
                .orElseThrow(() -> new BusinessException(ErrorCode.MENU_NOT_FOUND));
        return getMenuOptions(menu, false);
    }

    @Transactional(readOnly = true)
    public MenuOptionsResponse getOwnerMenuOptions(Long menuId, JwtUserDetails user) {
        Menu menu = menuRepository.findByMenuId(menuId)
                .orElseThrow(() -> new BusinessException(ErrorCode.MENU_NOT_FOUND));
        verifyStoreOwner(menu.getMenuCategory().getStore().getStoreId(), user);
        return getMenuOptions(menu, true);
    }

    private StoreMenusResponse getStoreMenus(Long storeId, boolean ownerView) {
        if (!storeRepository.existsById(storeId)) {
            throw new BusinessException(ErrorCode.STORE_NOT_FOUND);
        }

        List<Menu> menuList = ownerView
                ? menuRepository.findAllByStoreId(storeId)
                : menuRepository.findVisibleByStoreId(storeId);

        Map<Long, List<Menu>> menusByCategory = menuList.stream()
                .collect(Collectors.groupingBy(menu -> menu.getMenuCategory().getMcId()));

        List<MenuCategory> storeCategories = menuCategoryRepository
                .findAllByStore_StoreIdOrderBySortOrderAscMcIdAsc(storeId);
        List<CategorySummary> categories = storeCategories.stream()
                .map(category -> new CategorySummary(
                        category.getMcId(),
                        category.getCategoryName(),
                        category.getSortOrder(),
                        menusByCategory.getOrDefault(category.getMcId(), List.of()).stream()
                                .sorted(Comparator.comparing(Menu::getMenuId))
                                .map(menu -> new MenuSummary(
                                        menu.getMenuId(),
                                        menu.getMenuName(),
                                        menu.getMenuDescription(),
                                        menu.getPrice(),
                                        menu.getTaxPrice(),
                                        menu.getMenuImage(),
                                        menu.isSoldOut(),
                                        ownerView ? menu.isHide() : null
                                ))
                                .toList()
                ))
                .toList();

        return new StoreMenusResponse(storeId, categories);
    }

    private MenuOptionsResponse getMenuOptions(Menu menu, boolean ownerView) {
        Long menuId = menu.getMenuId();
        List<MenuOption> options = menuOptionRepository.findAllWithParentByMenuId(menuId);
        Map<Long, List<MenuOption>> childrenByParentId = options.stream()
                .filter(option -> option.getParent() != null)
                .collect(Collectors.groupingBy(option -> option.getParent().getMoId()));

        List<MenuOptionItem> roots = options.stream()
                .filter(option -> option.getParent() == null)
                .sorted(Comparator.comparing(MenuOption::getMoId))
                .map(option -> new MenuOptionItem(
                        option.getMoId(),
                        option.getOptionName(),
                        option.getOptionPrice(),
                        option.getTaxPrice(),
                        option.getIsRequired(),
                        childrenByParentId.getOrDefault(option.getMoId(), List.of()).stream()
                                .sorted(Comparator.comparing(MenuOption::getMoId))
                                .map(child -> new MenuOptionChild(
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
                ownerView ? menu.isHide() : null,
                roots
        );
    }

    private void verifyStoreOwner(Long storeId, JwtUserDetails user) {
        if (user == null || !EnumUserRole.OWNER.equals(user.getRole())
                || !storeRepository.existsByStoreIdAndUser_UserId(storeId, user.getUserId())) {
            throw new BusinessException(ErrorCode.MENU_STORE_MISMATCH);
        }
    }

    // POST
    @Transactional
    public void createMenuCategory(MenuCategoryRequest request, JwtUserDetails user) {
        if (user == null || !EnumUserRole.OWNER.equals(user.getRole())) {
            throw new BusinessException(ErrorCode.MENU_STORE_MISMATCH);
        }
        Store ownerStore = storeRepository.findByUser_UserId(user.getUserId())
                .filter(store -> storeRepository.existsByStoreIdAndUser_UserId(
                        store.getStoreId(), user.getUserId()))
                .orElseThrow(() -> new BusinessException(ErrorCode.STORE_NOT_FOUND));
        List<MenuCategory> categories = request.categories().stream()
                .map(category -> toMenuCategory(category, ownerStore))
                .toList();
        menuCategoryRepository.saveAll(categories);
    }

    private MenuCategory toMenuCategory(MenuCategoryItemRequest request, Store store) {
        return MenuCategory.builder()
                .store(store)
                .categoryName(request.categoryName())
                .sortOrder(request.sortOrder())
                .build();
    }

    @Transactional
    public void createMenu(MultipartFile img, MenuManageRequest request, JwtUserDetails user) {
        MenuCategory category = getOwnedCategory(request.mcId(), user);
        Menu savedMenu = menuRepository.save(toMenu(null, category, null, request));
        if (request.options() != null && !request.options().isEmpty()) {
            saveMenuOptions(savedMenu.getMenuId(), request.options());
        }
        if (img != null && !img.isEmpty()) {
            String fileName = imgUploadManager.saveMenuPic(savedMenu.getMenuId(), img);
            menuRepository.save(toMenu(savedMenu.getMenuId(), category, fileName, request));
        }
    }

    private void saveMenuOptions(Long menuId, List<MenuOptionsCreateRequest> optionRequests) {
        for (MenuOptionsCreateRequest optionRequest : optionRequests) {
            MenuOption parent = menuOptionRepository.save(toMenuOption(menuId, null, optionRequest));
            if (optionRequest.children() == null || optionRequest.children().isEmpty()) {
                continue;
            }
            List<MenuOption> children = optionRequest.children().stream()
                    .map(child -> toMenuOption(menuId, parent, child))
                    .toList();
            menuOptionRepository.saveAll(children);
        }
    }


    public void createMenuOptions(Long menuId, List<MenuOptionsCreateRequest> optionRequests, JwtUserDetails user) {
        Menu menu = menuRepository.findByMenuId(menuId)
                .orElseThrow(() -> new BusinessException(ErrorCode.MENU_NOT_FOUND));
        verifyStoreOwner(menu.getMenuCategory().getStore().getStoreId(), user);
        saveMenuOptions(menuId, optionRequests);
    }

    private MenuOption toMenuOption(Long menuId, MenuOption parent, MenuOptionsCreateRequest request) {
        return MenuOption.builder()
                .menuId(menuId)
                .parent(parent)
                .optionName(request.optionName())
                .optionPrice(request.optionPrice())
                .taxPrice(calculateTaxPrice(request.optionPrice()))
                .isRequired(request.isRequired())
                .build();
    }

    private MenuOption toMenuOption(Long menuId, MenuOption parent, MenuOptionChildRequest request) {
        return MenuOption.builder()
                .menuId(menuId)
                .parent(parent)
                .optionName(request.optionName())
                .optionPrice(request.optionPrice())
                .taxPrice(calculateTaxPrice(request.optionPrice()))
                .isRequired(request.isRequired())
                .build();
    }

    private int calculateTaxPrice(Integer price) {
        return (int) Math.round(price * 0.1);
    }

    // PUT
    public void updateMenu(MultipartFile img, MenuManageRequest request, JwtUserDetails user) {
        Menu currentMenu = menuRepository.findByMenuId(request.menuId())
                .orElseThrow(() -> new BusinessException(ErrorCode.MENU_NOT_FOUND));
        MenuCategory category = getOwnedCategory(request.mcId(), user);
        if (!currentMenu.getMenuCategory().getStore().getStoreId().equals(category.getStore().getStoreId())) {
            throw new BusinessException(ErrorCode.MENU_STORE_MISMATCH);
        }

        String oldImage = currentMenu.getMenuImage();
        String image = oldImage;
        if (img != null && !img.isEmpty()) {
            image = imgUploadManager.saveMenuPic(request.menuId(), img);
        }
        menuRepository.saveAndFlush(toMenu(request.menuId(), category, image, request));
        if (img != null && !img.isEmpty() && oldImage != null && !oldImage.isBlank()) {
            deleteMenuImage(request.menuId(), oldImage);
        }
    }

    private MenuCategory getOwnedCategory(Long mcId, JwtUserDetails user) {
        if (user == null || !EnumUserRole.OWNER.equals(user.getRole())) {
            throw new BusinessException(ErrorCode.MENU_STORE_MISMATCH);
        }
        Store ownerStore = storeRepository.findByUser_UserId(user.getUserId())
                .orElseThrow(() -> new BusinessException(ErrorCode.STORE_NOT_FOUND));
        verifyStoreOwner(ownerStore.getStoreId(), user);
        return menuCategoryRepository.findByMcIdAndStore_StoreId(mcId, ownerStore.getStoreId())
                .orElseThrow(() -> new BusinessException(ErrorCode.MENU_STORE_MISMATCH));
    }

    private Menu toMenu(Long menuId, MenuCategory category, String menuImage, MenuManageRequest request) {
        int taxPrice = (int) Math.round(request.price() * 0.1);
        return Menu.builder()
                .menuId(menuId)
                .menuCategory(category)
                .menuName(request.menuName())
                .menuDescription(request.menuDescription())
                .price(request.price())
                .taxPrice(taxPrice)
                .menuImage(menuImage)
                .soldOut(request.soldOut())
                .isHide(request.isHide())
                .build();
    }

    private void deleteMenuImage(Long menuId, String fileName) {
        Path menuDirectory = Paths.get(constFile.getUploadDirectory(), constFile.getMenuPic(), menuId.toString())
                .toAbsolutePath().normalize();
        Path imagePath = menuDirectory.resolve(fileName).normalize();
        if (imagePath.startsWith(menuDirectory)) {
            new File(imagePath.toString()).delete();
        }
    }

    // DELETE
}

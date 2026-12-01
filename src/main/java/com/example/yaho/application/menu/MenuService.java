package com.example.yaho.application.menu;

import com.example.yaho.application.menu.model.option.MenuOptionsResponse;
import com.example.yaho.application.menu.model.menu.MenuCreateRequest;
import com.example.yaho.application.menu.model.menu.MenuUpdateRequest;
import com.example.yaho.application.menu.model.menu.MenuStatusUpdateRequest;
import com.example.yaho.application.menu.model.category.CategoryGetRes;
import com.example.yaho.application.menu.model.menu.MenuGetRes;
import com.example.yaho.application.menu.model.option.MenuOptionGetParentsRes;
import com.example.yaho.application.menu.model.option.MenuOptionChildGetRes;
import com.example.yaho.application.menu.model.category.MenuCategoryItemRequest;
import com.example.yaho.application.menu.model.category.MenuCategoryGetRes;
import com.example.yaho.application.menu.model.category.MenuCategoryUpdateRequest;
import com.example.yaho.application.menu.model.category.MenuCategoryOrderRequest;
import com.example.yaho.application.menu.model.option.MenuOptionsCreateRequest;
import com.example.yaho.application.menu.model.option.MenuOptionPostReq;
import com.example.yaho.application.menu.model.option.MenuOptionPutReq;
import com.example.yaho.application.menu.model.option.MenuOptionChildRequest;
import com.example.yaho.application.menu.model.menu.StoreMenusResponse;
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
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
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
    public List<MenuCategoryGetRes> getUserStoreCategories(Long storeId) {
        if (!storeRepository.existsById(storeId)) {
            throw new BusinessException(ErrorCode.STORE_NOT_FOUND);
        }

        return menuCategoryRepository.findAllByStore_StoreIdOrderBySortOrderAscMcIdAsc(storeId).stream()
                .map(category -> new MenuCategoryGetRes(
                        category.getMcId(),
                        category.getCategoryName(),
                        category.getSortOrder()))
                .toList();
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
        List<CategoryGetRes> categories = storeCategories.stream()
                .map(category -> new CategoryGetRes(
                        category.getMcId(),
                        category.getCategoryName(),
                        category.getSortOrder(),
                        menusByCategory.getOrDefault(category.getMcId(), List.of()).stream()
                                .sorted(Comparator.comparing(Menu::getMenuId))
                                .map(menu -> new MenuGetRes(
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

        List<MenuOptionGetParentsRes> roots = options.stream()
                .filter(option -> option.getParent() == null)
                .sorted(Comparator.comparing(MenuOption::getMoId))
                .map(option -> new MenuOptionGetParentsRes(
                        option.getMoId(),
                        option.getOptionName(),
                        option.getOptionPrice(),
                        option.getTaxPrice(),
                        option.getIsRequired(),
                        childrenByParentId.getOrDefault(option.getMoId(), List.of()).stream()
                                .sorted(Comparator.comparing(MenuOption::getMoId))
                                .map(child -> new MenuOptionChildGetRes(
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
            throw new BusinessException(ErrorCode.ACCESS_DENIED);
        }
    }

    // POST
    @Transactional
    public void createMenuCategory(MenuCategoryItemRequest request, JwtUserDetails user) {
        if (user == null || !EnumUserRole.OWNER.equals(user.getRole())) {
            throw new BusinessException(ErrorCode.ACCESS_DENIED);
        }
        Store ownerStore = storeRepository.findByUser_UserId(user.getUserId())
                .filter(store -> storeRepository.existsByStoreIdAndUser_UserId(
                        store.getStoreId(), user.getUserId()))
                .orElseThrow(() -> new BusinessException(ErrorCode.STORE_NOT_FOUND));
        Integer sortOrder = request.sortOrder();
        if (sortOrder == null) {
            Integer maxSortOrder = menuCategoryRepository.findMaxSortOrderByStoreId(ownerStore.getStoreId());
            if (maxSortOrder != null && maxSortOrder == Integer.MAX_VALUE) {
                throw new BusinessException(ErrorCode.INVALID_MENU_CATEGORY);
            }
            sortOrder = maxSortOrder == null ? 0 : maxSortOrder + 1;
        }
        menuCategoryRepository.save(toMenuCategory(request, ownerStore, sortOrder));
    }

    @Transactional
    public void updateMenuCategory(MenuCategoryUpdateRequest request, JwtUserDetails user) {
        MenuCategory category = getOwnedCategory(request.mcId(), user);
        category.changeCategoryName(request.categoryName());
    }

    @Transactional
    public void updateMenuCategoryOrder(List<MenuCategoryOrderRequest> requests, JwtUserDetails user) {
        if (user == null || !EnumUserRole.OWNER.equals(user.getRole())) {
            throw new BusinessException(ErrorCode.ACCESS_DENIED);
        }
        Store ownerStore = storeRepository.findByUser_UserId(user.getUserId())
                .orElseThrow(() -> new BusinessException(ErrorCode.STORE_NOT_FOUND));
        verifyStoreOwner(ownerStore.getStoreId(), user);

        List<MenuCategory> categories = menuCategoryRepository
                .findAllByStore_StoreIdOrderBySortOrderAscMcIdAsc(ownerStore.getStoreId());
        Set<Long> expectedCategoryIds = categories.stream()
                .map(MenuCategory::getMcId)
                .collect(Collectors.toSet());
        Set<Long> requestedCategoryIds = new HashSet<>();
        Set<Integer> requestedSortOrders = new HashSet<>();
        if (requests.size() != categories.size()
                || requests.stream().anyMatch(request ->
                        !requestedCategoryIds.add(request.mcId())
                                || !requestedSortOrders.add(request.sortOrder()))
                || !requestedCategoryIds.equals(expectedCategoryIds)) {
            throw new BusinessException(ErrorCode.INVALID_MENU_CATEGORY);
        }

        Map<Long, MenuCategory> categoriesById = categories.stream()
                .collect(Collectors.toMap(MenuCategory::getMcId, category -> category));
        requests.forEach(request -> categoriesById.get(request.mcId()).changeSortOrder(request.sortOrder()));
        menuCategoryRepository.saveAll(categories);
    }

    private MenuCategory toMenuCategory(MenuCategoryItemRequest request, Store store, Integer sortOrder) {
        return MenuCategory.builder()
                .store(store)
                .categoryName(request.categoryName())
                .sortOrder(sortOrder)
                .build();
    }

    @Transactional
    public void createMenu(MultipartFile img, MenuCreateRequest request, JwtUserDetails user) {
        MenuCategory category = getOwnedCategory(request.mcId(), user);
        Menu savedMenu = menuRepository.save(toMenu(null, category, null, request));
        if (request.options() != null && !request.options().isEmpty()) {
            saveNewMenuOptions(savedMenu.getMenuId(), request.options());
        }
        if (img != null && !img.isEmpty()) {
            String fileName = imgUploadManager.saveMenuPic(savedMenu.getMenuId(), img);
            menuRepository.save(toMenu(savedMenu.getMenuId(), category, fileName, request));
        }
    }

    private void saveNewMenuOptions(Long menuId, List<MenuOptionPostReq> optionRequests) {
        for (MenuOptionPostReq optionRequest : optionRequests) {
            MenuOption parent = menuOptionRepository.save(toMenuOption(menuId, optionRequest));
            if (optionRequest.children() == null || optionRequest.children().isEmpty()) {
                continue;
            }
            List<MenuOption> children = optionRequest.children().stream()
                    .map(child -> toMenuOption(menuId, parent, child))
                    .toList();
            menuOptionRepository.saveAll(children);
        }
    }

    private void saveMenuOptions(Long menuId, List<MenuOptionsCreateRequest> optionRequests) {
        for (MenuOptionsCreateRequest optionRequest : optionRequests) {
            if (optionRequest.parentId() != null) {
                if (optionRequest.children() != null && !optionRequest.children().isEmpty()) {
                    throw new BusinessException(ErrorCode.INVALID_MENU_OPTION);
                }

                MenuOption parent = menuOptionRepository.findById(optionRequest.parentId())
                        .filter(option -> option.getMenuId().equals(menuId) && option.getParent() == null)
                        .orElseThrow(() -> new BusinessException(ErrorCode.INVALID_MENU_OPTION));
                menuOptionRepository.save(toMenuOption(menuId, parent, optionRequest));
                continue;
            }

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


    @Transactional
    public void createMenuOptions(Long menuId, List<MenuOptionsCreateRequest> optionRequests, JwtUserDetails user) {
        Menu menu = menuRepository.findByMenuId(menuId)
                .orElseThrow(() -> new BusinessException(ErrorCode.MENU_NOT_FOUND));
        verifyStoreOwner(menu.getMenuCategory().getStore().getStoreId(), user);
        saveMenuOptions(menuId, optionRequests);
    }

    @Transactional
    public void updateMenuOption(MenuOptionPutReq request, JwtUserDetails user) {
        MenuOption option = menuOptionRepository.findById(request.moId())
                .orElseThrow(() -> new BusinessException(ErrorCode.INVALID_MENU_OPTION));
        Menu menu = menuRepository.findByMenuId(option.getMenuId())
                .orElseThrow(() -> new BusinessException(ErrorCode.MENU_NOT_FOUND));
        verifyStoreOwner(menu.getMenuCategory().getStore().getStoreId(), user);

        boolean isParent = option.getParent() == null;
        if (isParent && request.isRequired() == null) {
            throw new BusinessException(ErrorCode.INVALID_MENU_OPTION);
        }

        int optionPrice = isParent ? 0 : request.optionPrice();
        option.updateOption(
                request.optionName(),
                optionPrice,
                calculateTaxPrice(optionPrice),
                isParent && Boolean.TRUE.equals(request.isRequired())
        );
    }

    //부모옵션 생성
    private MenuOption toMenuOption(Long menuId, MenuOption parent, MenuOptionsCreateRequest request) {
        int optionPrice = parent == null ? 0 : request.optionPrice();
        return MenuOption.builder()
                .menuId(menuId)
                .parent(parent)
                .optionName(request.optionName())
                .optionPrice(optionPrice)
                .taxPrice(calculateTaxPrice(optionPrice))
                .isRequired(parent == null && request.isRequired())
                .build();
    }

    //자식옵션 생성
    private MenuOption toMenuOption(Long menuId, MenuOption parent, MenuOptionChildRequest request) {
        return MenuOption.builder()
                .menuId(menuId)
                .parent(parent)
                .optionName(request.optionName())
                .optionPrice(request.optionPrice())
                .taxPrice(calculateTaxPrice(request.optionPrice()))
                .isRequired(false)
                .build();
    }

    private MenuOption toMenuOption(Long menuId, MenuOptionPostReq request) {
        return MenuOption.builder()
                .menuId(menuId)
                .optionName(request.optionName())
                .optionPrice(0)
                .taxPrice(calculateTaxPrice(0))
                .isRequired(request.isRequired())
                .build();
    }

    private int calculateTaxPrice(Integer price) {
        return (int) Math.round(price * 0.1);
    }

    // PUT
    public void updateMenu(MultipartFile img, MenuUpdateRequest request, JwtUserDetails user) {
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

    @Transactional
    public void updateMenuStatus(MenuStatusUpdateRequest request, JwtUserDetails user) {
        if (request.soldOut() == null && request.isHide() == null) {
            throw new BusinessException(ErrorCode.INVALID_MENU_UPDATE);
        }

        Menu menu = menuRepository.findByMenuId(request.menuId())
                .orElseThrow(() -> new BusinessException(ErrorCode.MENU_NOT_FOUND));
        verifyStoreOwner(menu.getMenuCategory().getStore().getStoreId(), user);

        if (request.soldOut() != null) {
            menu.changeSoldOut(request.soldOut());
        }
        if (request.isHide() != null) {
            menu.changeHide(request.isHide());
        }
    }

    private MenuCategory getOwnedCategory(Long mcId, JwtUserDetails user) {
        if (user == null || !EnumUserRole.OWNER.equals(user.getRole())) {
            throw new BusinessException(ErrorCode.ACCESS_DENIED);
        }
        Store ownerStore = storeRepository.findByUser_UserId(user.getUserId())
                .orElseThrow(() -> new BusinessException(ErrorCode.STORE_NOT_FOUND));
        verifyStoreOwner(ownerStore.getStoreId(), user);
        return menuCategoryRepository.findByMcIdAndStore_StoreId(mcId, ownerStore.getStoreId())
                .orElseThrow(() -> new BusinessException(ErrorCode.MENU_STORE_MISMATCH));
    }

    private Menu toMenu(Long menuId, MenuCategory category, String menuImage, MenuCreateRequest request) {
        return toMenu(menuId, category, menuImage, request.menuName(), request.menuDescription(),
                request.price(), request.soldOut(), request.isHide());
    }

    private Menu toMenu(Long menuId, MenuCategory category, String menuImage, MenuUpdateRequest request) {
        return toMenu(menuId, category, menuImage, request.menuName(), request.menuDescription(),
                request.price(), request.soldOut(), request.isHide());
    }

    private Menu toMenu(
            Long menuId,
            MenuCategory category,
            String menuImage,
            String menuName,
            String menuDescription,
            Integer price,
            boolean soldOut,
            boolean isHide) {
        int taxPrice = (int) Math.round(price * 0.1);
        return Menu.builder()
                .menuId(menuId)
                .menuCategory(category)
                .menuName(menuName)
                .menuDescription(menuDescription)
                .price(price)
                .taxPrice(taxPrice)
                .menuImage(menuImage)
                .soldOut(soldOut)
                .isHide(isHide)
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

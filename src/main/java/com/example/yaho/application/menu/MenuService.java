package com.example.yaho.application.menu;

import com.example.yaho.application.menu.model.option.MenuOptionGetRes;
import com.example.yaho.application.menu.model.menu.MenuPostReq;
import com.example.yaho.application.menu.model.menu.MenuPutReq;
import com.example.yaho.application.menu.model.menu.MenuStatusPatchReq;
import com.example.yaho.application.menu.model.category.MenuCategoryWithMenusGetRes;
import com.example.yaho.application.menu.model.menu.MenuItemGetRes;
import com.example.yaho.application.menu.model.option.MenuOptionGetParentsRes;
import com.example.yaho.application.menu.model.option.MenuOptionChildGetRes;
import com.example.yaho.application.menu.model.category.MenuCategoryPostReq;
import com.example.yaho.application.menu.model.category.MenuCategoryGetRes;
import com.example.yaho.application.menu.model.category.MenuCategoryPatchReq;
import com.example.yaho.application.menu.model.category.MenuCategoryOrderPatchReq;
import com.example.yaho.application.menu.model.option.MenuOptionDto;
import com.example.yaho.application.menu.model.option.MenuOptionPostReq;
import com.example.yaho.application.menu.model.option.MenuOptionPutReq;
import com.example.yaho.application.menu.model.option.MenuOptionChildDto;
import com.example.yaho.application.menu.model.menu.MenuGetRes;
import com.example.yaho.application.cart.CartService;
import com.example.yaho.application.store.StoreRepository;
import com.example.yaho.configuration.exception.BusinessException;
import com.example.yaho.configuration.exception.ErrorCode;
import com.example.yaho.configuration.enumCode.model.menu.EnumMenuStatus;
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
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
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
    private final CartService cartService;

    // 유저에게는 판매중/품절만, 사장에게는 숨김까지 보인다. DELETED는 어디에도 노출되지 않는다.
    private static final List<EnumMenuStatus> USER_VISIBLE_STATUSES =
            List.of(EnumMenuStatus.ON_SALE, EnumMenuStatus.SOLD_OUT);
    private static final List<EnumMenuStatus> OWNER_VISIBLE_STATUSES =
            List.of(EnumMenuStatus.ON_SALE, EnumMenuStatus.SOLD_OUT, EnumMenuStatus.HIDDEN);

    // GET
    @Transactional(readOnly = true)
    public MenuGetRes getUserStoreMenus(Long storeId) {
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
    public MenuGetRes getOwnerStoreMenus(Long storeId, JwtUserDetails user) {
        verifyStoreOwner(storeId, user);
        return getStoreMenus(storeId, true);
    }

    @Transactional(readOnly = true)
    public MenuOptionGetRes getUserMenuOptions(Long menuId) {
        Menu menu = menuRepository.findByMenuIdAndStatusIn(menuId, USER_VISIBLE_STATUSES)
                .orElseThrow(() -> new BusinessException(ErrorCode.MENU_NOT_FOUND));
        return getMenuOptions(menu, false);
    }

    @Transactional(readOnly = true)
    public MenuOptionGetRes getOwnerMenuOptions(Long menuId, JwtUserDetails user) {
        Menu menu = menuRepository.findByMenuIdAndStatusIn(menuId, OWNER_VISIBLE_STATUSES)
                .orElseThrow(() -> new BusinessException(ErrorCode.MENU_NOT_FOUND));
        verifyStoreOwner(menu.getStore().getStoreId(), user);
        return getMenuOptions(menu, true);
    }

    private MenuGetRes getStoreMenus(Long storeId, boolean ownerView) {
        if (!storeRepository.existsById(storeId)) {
            throw new BusinessException(ErrorCode.STORE_NOT_FOUND);
        }

        List<Menu> menuList = ownerView
                ? menuRepository.findAllByStoreIdAndStatusIn(storeId, OWNER_VISIBLE_STATUSES)
                : menuRepository.findAllByStoreIdAndStatusIn(storeId, USER_VISIBLE_STATUSES);

        Map<Long, List<Menu>> menusByCategory = menuList.stream()
                .filter(menu -> menu.getMenuCategory() != null)
                .collect(Collectors.groupingBy(menu -> menu.getMenuCategory().getMcId()));
        List<MenuItemGetRes> uncategorizedMenus = menuList.stream()
                .filter(menu -> menu.getMenuCategory() == null)
                .sorted(Comparator.comparing(Menu::getMenuId))
                .map(this::toMenuItemRes)
                .toList();

        List<MenuCategory> storeCategories = menuCategoryRepository
                .findAllByStore_StoreIdOrderBySortOrderAscMcIdAsc(storeId);
        List<MenuCategoryWithMenusGetRes> categories = storeCategories.stream()
                .map(category -> new MenuCategoryWithMenusGetRes(
                        category.getMcId(),
                        category.getCategoryName(),
                        category.getSortOrder(),
                        menusByCategory.getOrDefault(category.getMcId(), List.of()).stream()
                                .sorted(Comparator.comparing(Menu::getMenuId))
                                .map(this::toMenuItemRes)
                                .toList()
                ))
                .toList();

        return new MenuGetRes(storeId, categories, uncategorizedMenus);
    }

    private MenuItemGetRes toMenuItemRes(Menu menu) {
        return new MenuItemGetRes(
                menu.getMenuId(),
                menu.getMenuName(),
                menu.getMenuDescription(),
                menu.getPrice(),
                menu.getTaxPrice(),
                menu.getMenuImage(),
                menu.getStatus()
        );
    }

    private MenuOptionGetRes getMenuOptions(Menu menu, boolean ownerView) {
        Long menuId = menu.getMenuId();
        List<MenuOption> options = menuOptionRepository.findAllWithParentByMenuIdAndStatusNot(menuId, EnumMenuStatus.DELETED);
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

        return new MenuOptionGetRes(
                menu.getMenuId(),
                menu.getMenuName(),
                menu.getMenuDescription(),
                menu.getPrice(),
                menu.getTaxPrice(),
                menu.getMenuImage(),
                menu.getStatus(),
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
    public void createMenuCategory(MenuCategoryPostReq request, JwtUserDetails user) {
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
    public void updateMenuCategory(MenuCategoryPatchReq request, JwtUserDetails user) {
        MenuCategory category = getOwnedCategory(request.mcId(), user);
        category.changeCategoryName(request.categoryName());
    }

    @Transactional
    public void updateMenuCategoryOrder(List<MenuCategoryOrderPatchReq> requests, JwtUserDetails user) {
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

    private MenuCategory toMenuCategory(MenuCategoryPostReq request, Store store, Integer sortOrder) {
        return MenuCategory.builder()
                .store(store)
                .categoryName(request.categoryName())
                .sortOrder(sortOrder)
                .build();
    }

    @Transactional
    public void createMenu(MultipartFile img, MenuPostReq request, JwtUserDetails user) {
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

    private void saveMenuOptions(Long menuId, List<MenuOptionDto> optionRequests) {
        for (MenuOptionDto optionRequest : optionRequests) {
            if (optionRequest.parentId() != null) {
                if (optionRequest.children() != null && !optionRequest.children().isEmpty()) {
                    throw new BusinessException(ErrorCode.INVALID_MENU_OPTION);
                }

                MenuOption parent = menuOptionRepository.findById(optionRequest.parentId())
                        .filter(option -> option.getMenuId().equals(menuId) && option.getParent() == null
                                && !option.isDeleted())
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
    public void createMenuOptions(Long menuId, List<MenuOptionDto> optionRequests, JwtUserDetails user) {
        Menu menu = menuRepository.findByMenuIdAndStatusIn(menuId, OWNER_VISIBLE_STATUSES)
                .orElseThrow(() -> new BusinessException(ErrorCode.MENU_NOT_FOUND));
        verifyStoreOwner(menu.getStore().getStoreId(), user);
        saveMenuOptions(menuId, optionRequests);
    }

    @Transactional
    public void updateMenuOption(Long moId, MenuOptionPutReq request, JwtUserDetails user) {
        MenuOption option = menuOptionRepository.findById(moId)
                .filter(found -> !found.isDeleted())
                .orElseThrow(() -> new BusinessException(ErrorCode.INVALID_MENU_OPTION));
        Menu menu = menuRepository.findByMenuIdAndStatusIn(option.getMenuId(), OWNER_VISIBLE_STATUSES)
                .orElseThrow(() -> new BusinessException(ErrorCode.MENU_NOT_FOUND));
        verifyStoreOwner(menu.getStore().getStoreId(), user);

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
    private MenuOption toMenuOption(Long menuId, MenuOption parent, MenuOptionDto request) {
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
    private MenuOption toMenuOption(Long menuId, MenuOption parent, MenuOptionChildDto request) {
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
    public void updateMenu(MultipartFile img, MenuPutReq request, JwtUserDetails user) {
        Menu currentMenu = menuRepository.findByMenuIdAndStatusIn(request.menuId(), OWNER_VISIBLE_STATUSES)
                .orElseThrow(() -> new BusinessException(ErrorCode.MENU_NOT_FOUND));
        MenuCategory category = getOwnedCategory(request.mcId(), user);
        if (!currentMenu.getStore().getStoreId().equals(category.getStore().getStoreId())) {
            throw new BusinessException(ErrorCode.MENU_STORE_MISMATCH);
        }

        String oldImage = currentMenu.getMenuImage();
        String image = oldImage;
        if (img != null && !img.isEmpty()) {
            image = imgUploadManager.saveMenuPic(request.menuId(), img);
        }
        menuRepository.saveAndFlush(toMenu(request.menuId(), category, image, request));
        if (EnumMenuStatus.HIDDEN.equals(request.status())) {
            cartService.deleteCartsByMenuIds(List.of(request.menuId()));
        }
        if (img != null && !img.isEmpty() && oldImage != null && !oldImage.isBlank()) {
            deleteMenuImage(request.menuId(), oldImage);
        }
    }

    @Transactional
    public void updateMenuStatus(MenuStatusPatchReq request, JwtUserDetails user) {
        // 삭제는 DELETE API로만 가능하다.
        EnumMenuStatus status = normalizeStatus(request.status());

        Menu menu = menuRepository.findByMenuIdAndStatusIn(request.menuId(), OWNER_VISIBLE_STATUSES)
                .orElseThrow(() -> new BusinessException(ErrorCode.MENU_NOT_FOUND));
        verifyStoreOwner(menu.getStore().getStoreId(), user);

        switch (status) {
            case ON_SALE -> menu.putOnSale();
            case SOLD_OUT -> menu.soldOut();
            case HIDDEN -> {
                menu.hide();
                cartService.deleteCartsByMenuIds(List.of(menu.getMenuId()));
            }
            default -> throw new BusinessException(ErrorCode.INVALID_MENU_UPDATE);
        }
    }

    // 등록/수정 요청의 status 검증. 미지정이면 판매중, DELETED는 허용하지 않는다.
    private EnumMenuStatus normalizeStatus(EnumMenuStatus status) {
        if (status == null) {
            return EnumMenuStatus.ON_SALE;
        }
        if (EnumMenuStatus.DELETED.equals(status)) {
            throw new BusinessException(ErrorCode.INVALID_MENU_UPDATE);
        }
        return status;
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

    private Menu toMenu(Long menuId, MenuCategory category, String menuImage, MenuPostReq request) {
        return toMenu(menuId, category, menuImage, request.menuName(), request.menuDescription(),
                request.price(), normalizeStatus(request.status()));
    }

    private Menu toMenu(Long menuId, MenuCategory category, String menuImage, MenuPutReq request) {
        return toMenu(menuId, category, menuImage, request.menuName(), request.menuDescription(),
                request.price(), normalizeStatus(request.status()));
    }

    private Menu toMenu(
            Long menuId,
            MenuCategory category,
            String menuImage,
            String menuName,
            String menuDescription,
            Integer price,
            EnumMenuStatus status) {
        int taxPrice = (int) Math.round(price * 0.1);
        return Menu.builder()
                .menuId(menuId)
                .menuCategory(category)
                .store(category.getStore())
                .menuName(menuName)
                .menuDescription(menuDescription)
                .price(price)
                .taxPrice(taxPrice)
                .menuImage(menuImage)
                .status(status)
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
    // 모든 삭제 API는 사용자(OWNER) 검증을 가장 먼저 수행한다.
    // 요청 중 하나라도 존재하지 않거나 본인 가게 소유가 아니면 전체를 롤백한다.

    // 카테고리 삭제: 소속 메뉴는 숨김 처리하고 카테고리 연결(FK)을 끊은 뒤, 카테고리를 실제 삭제한다.
    @Transactional
    public void deleteMenuCategories(List<Long> mcIds, JwtUserDetails user) {
        verifyOwnerUser(user);
        Set<Long> ids = distinctIds(mcIds, ErrorCode.INVALID_MENU_CATEGORY);
        Store ownerStore = getOwnerStore(user);

        List<MenuCategory> categories = menuCategoryRepository.findAllById(ids);
        if (categories.size() != ids.size()) {
            throw new BusinessException(ErrorCode.MENU_CATEGORY_NOT_FOUND);
        }
        boolean otherStoreCategory = categories.stream()
                .anyMatch(category -> !category.getStore().getStoreId().equals(ownerStore.getStoreId()));
        if (otherStoreCategory) {
            throw new BusinessException(ErrorCode.ACCESS_DENIED);
        }

        // 삭제된 메뉴는 DELETED 상태를 유지하고, 나머지는 HIDDEN으로 바꾼다. FK는 모두 끊는다.
        List<Menu> menus = menuRepository.findAllByMenuCategory_McIdIn(ids);
        List<Menu> hideTargets = menus.stream()
                .filter(menu -> !menu.isDeleted())
                .toList();
        hideTargets.forEach(Menu::hide);
        cartService.deleteCartsByMenuIds(hideTargets.stream().map(Menu::getMenuId).toList());
        menus.forEach(Menu::detachCategory);
        menuRepository.flush();

        menuCategoryRepository.deleteAll(categories);
    }

    // 메뉴 삭제: 하위 옵션을 함께 삭제 처리하고 장바구니 항목과 업로드 이미지를 지운다.
    @Transactional
    public void deleteMenus(List<Long> menuIds, JwtUserDetails user) {
        verifyOwnerUser(user);
        Set<Long> ids = distinctIds(menuIds, ErrorCode.INVALID_MENU_UPDATE);
        Store ownerStore = getOwnerStore(user);

        List<Menu> menus = menuRepository.findAllWithStoreByMenuIdInAndStatusNot(ids, EnumMenuStatus.DELETED);
        if (menus.size() != ids.size()) {
            throw new BusinessException(ErrorCode.MENU_NOT_FOUND);
        }
        boolean otherStoreMenu = menus.stream()
                .anyMatch(menu -> !menu.getStore().getStoreId().equals(ownerStore.getStoreId()));
        if (otherStoreMenu) {
            throw new BusinessException(ErrorCode.ACCESS_DENIED);
        }

        softDeleteMenus(menus);
    }

    // 옵션 삭제: parent를 삭제하면 child도 함께 삭제하고, child만 삭제하면 해당 child만 삭제한다.
    @Transactional
    public void deleteMenuOptions(Long menuId, List<Long> moIds, JwtUserDetails user) {
        verifyOwnerUser(user);
        Set<Long> ids = distinctIds(moIds, ErrorCode.INVALID_MENU_OPTION);

        Menu menu = menuRepository.findByMenuIdAndStatusIn(menuId, OWNER_VISIBLE_STATUSES)
                .orElseThrow(() -> new BusinessException(ErrorCode.MENU_NOT_FOUND));
        verifyStoreOwner(menu.getStore().getStoreId(), user);

        List<MenuOption> requested = menuOptionRepository
                .findAllWithParentByMoIdInAndMenuIdAndStatusNot(ids, menuId, EnumMenuStatus.DELETED);
        if (requested.size() != ids.size()) {
            throw new BusinessException(ErrorCode.INVALID_MENU_OPTION);
        }

        // parent와 child가 함께 요청돼도 중복 없이 처리하기 위해 moId 기준으로 모은다.
        Map<Long, MenuOption> targets = new LinkedHashMap<>();
        requested.forEach(option -> targets.put(option.getMoId(), option));

        Set<Long> parentIds = requested.stream()
                .filter(option -> option.getParent() == null)
                .map(MenuOption::getMoId)
                .collect(Collectors.toSet());
        if (!parentIds.isEmpty()) {
            menuOptionRepository.findAllByParent_MoIdInAndStatusNot(parentIds, EnumMenuStatus.DELETED)
                    .forEach(child -> targets.putIfAbsent(child.getMoId(), child));
        }

        targets.values().forEach(MenuOption::delete);
        cartService.deleteCartsByMenuOptionIds(targets.keySet());
    }

    // 메뉴 soft delete 공통 처리 (삭제되지 않은 메뉴만 전달받는다)
    private void softDeleteMenus(List<Menu> menus) {
        List<Long> menuIds = menus.stream().map(Menu::getMenuId).toList();

        List<MenuOption> options = menuOptionRepository
                .findAllByMenuIdInAndStatusNot(menuIds, EnumMenuStatus.DELETED);
        options.forEach(MenuOption::delete);

        cartService.deleteCartsByMenuIds(menuIds);

        List<Long> imageMenuIds = menus.stream()
                .filter(menu -> menu.getMenuImage() != null && !menu.getMenuImage().isBlank())
                .map(Menu::getMenuId)
                .toList();
        menus.forEach(Menu::delete);
        removeMenuImagesAfterCommit(imageMenuIds);
    }

    // 트랜잭션이 롤백되면 이미지가 사라지지 않도록 커밋 이후에 파일을 지운다.
    private void removeMenuImagesAfterCommit(Collection<Long> menuIds) {
        if (menuIds.isEmpty()) {
            return;
        }
        List<Long> removeIds = new ArrayList<>(menuIds);
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                removeIds.forEach(imgUploadManager::removeMenuDirectory);
            }
        });
    }

    private void verifyOwnerUser(JwtUserDetails user) {
        if (user == null || !EnumUserRole.OWNER.equals(user.getRole())) {
            throw new BusinessException(ErrorCode.ACCESS_DENIED);
        }
    }

    private Store getOwnerStore(JwtUserDetails user) {
        Store ownerStore = storeRepository.findByUser_UserId(user.getUserId())
                .orElseThrow(() -> new BusinessException(ErrorCode.STORE_NOT_FOUND));
        verifyStoreOwner(ownerStore.getStoreId(), user);
        return ownerStore;
    }

    // 요청 ids의 null/빈 값을 검증하고 중복을 제거한다.
    private Set<Long> distinctIds(List<Long> ids, ErrorCode errorCode) {
        if (ids == null || ids.isEmpty() || ids.stream().anyMatch(id -> id == null)) {
            throw new BusinessException(errorCode);
        }
        return new LinkedHashSet<>(ids);
    }
}

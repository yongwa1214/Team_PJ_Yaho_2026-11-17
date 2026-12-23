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
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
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
    // 정렬: 카테고리는 sortOrder, 그 안의 메뉴와 옵션은 id 순(조회 쿼리의 ORDER BY)을 그대로 사용한다.
    @Transactional(readOnly = true)
    public MenuGetRes getUserStoreMenus(Long storeId) {
        verifyStoreExists(storeId);
        return getStoreMenus(storeId, USER_VISIBLE_STATUSES);
    }

    @Transactional(readOnly = true)
    public List<MenuCategoryGetRes> getUserStoreCategories(Long storeId) {
        verifyStoreExists(storeId);
        return findStoreCategories(storeId).stream()
                .map(category -> new MenuCategoryGetRes(
                        category.getMcId(),
                        category.getCategoryName(),
                        category.getSortOrder()))
                .toList();
    }

    @Transactional(readOnly = true)
    public MenuGetRes getOwnerStoreMenus(Long storeId, JwtUserDetails user) {
        verifyStoreOwner(storeId, user);
        return getStoreMenus(storeId, OWNER_VISIBLE_STATUSES);
    }

    @Transactional(readOnly = true)
    public MenuOptionGetRes getUserMenuOptions(Long menuId) {
        Menu menu = menuRepository.findByMenuIdAndStatusIn(menuId, USER_VISIBLE_STATUSES)
                .orElseThrow(() -> new BusinessException(ErrorCode.MENU_NOT_FOUND));
        return getMenuOptions(menu);
    }

    @Transactional(readOnly = true)
    public MenuOptionGetRes getOwnerMenuOptions(Long menuId, JwtUserDetails user) {
        return getMenuOptions(getOwnedMenu(menuId, user));
    }

    private MenuGetRes getStoreMenus(Long storeId, List<EnumMenuStatus> statuses) {
        List<Menu> menuList = menuRepository.findAllByStoreIdAndStatusIn(storeId, statuses);

        Map<Long, List<Menu>> menusByCategory = menuList.stream()
                .filter(menu -> menu.getMenuCategory() != null)
                .collect(Collectors.groupingBy(menu -> menu.getMenuCategory().getMcId()));
        List<Menu> uncategorizedMenus = menuList.stream()
                .filter(menu -> menu.getMenuCategory() == null)
                .toList();

        List<MenuCategoryWithMenusGetRes> categories = findStoreCategories(storeId).stream()
                .map(category -> new MenuCategoryWithMenusGetRes(
                        category.getMcId(),
                        category.getCategoryName(),
                        category.getSortOrder(),
                        toMenuItemResList(menusByCategory.getOrDefault(category.getMcId(), List.of()))
                ))
                .toList();

        return new MenuGetRes(storeId, categories, toMenuItemResList(uncategorizedMenus));
    }

    private List<MenuItemGetRes> toMenuItemResList(List<Menu> menus) {
        return menus.stream()
                .map(menu -> new MenuItemGetRes(
                        menu.getMenuId(),
                        menu.getMenuName(),
                        menu.getMenuDescription(),
                        menu.getPrice(),
                        menu.getTaxPrice(),
                        toMenuImageUrl(menu.getMenuId(), menu.getMenuImage()),
                        menu.getStatus()
                ))
                .toList();
    }

    // DB에는 파일명만 저장되므로 응답할 때 /pic/menu/{menuId}/{파일명} 경로로 조립한다. 이미지가 없으면 null
    private String toMenuImageUrl(Long menuId, String fileName) {
        if (fileName == null || fileName.isBlank()) {
            return null;
        }
        String folder = constFile.getMenuPic().replaceAll("^/+|/+$", "");
        return "/pic/" + folder + "/" + menuId + "/" + fileName;
    }

    private MenuOptionGetRes getMenuOptions(Menu menu) {
        List<MenuOption> options = menuOptionRepository
                .findAllWithParentByMenuIdAndStatusNot(menu.getMenuId(), EnumMenuStatus.DELETED);
        Map<Long, List<MenuOption>> childrenByParentId = options.stream()
                .filter(option -> option.getParent() != null)
                .collect(Collectors.groupingBy(option -> option.getParent().getMoId()));

        List<MenuOptionGetParentsRes> roots = options.stream()
                .filter(option -> option.getParent() == null)
                .map(option -> new MenuOptionGetParentsRes(
                        option.getMoId(),
                        option.getOptionName(),
                        option.getOptionPrice(),
                        option.getTaxPrice(),
                        option.getIsRequired(),
                        childrenByParentId.getOrDefault(option.getMoId(), List.of()).stream()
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
                toMenuImageUrl(menu.getMenuId(), menu.getMenuImage()),
                menu.getStatus(),
                roots
        );
    }

    // POST
    @Transactional
    public void createMenuCategory(MenuCategoryPostReq request, JwtUserDetails user) {
        Store ownerStore = getOwnerStore(user);
        Integer sortOrder = request.sortOrder();
        if (sortOrder == null) {
            Integer maxSortOrder = menuCategoryRepository.findMaxSortOrderByStoreId(ownerStore.getStoreId());
            if (maxSortOrder != null && maxSortOrder == Integer.MAX_VALUE) {
                throw new BusinessException(ErrorCode.INVALID_MENU_CATEGORY);
            }
            sortOrder = maxSortOrder == null ? 0 : maxSortOrder + 1;
        }
        menuCategoryRepository.save(MenuCategory.builder()
                .store(ownerStore)
                .categoryName(request.categoryName())
                .sortOrder(sortOrder)
                .build());
    }

    @Transactional
    public void createMenu(MultipartFile img, MenuPostReq request, JwtUserDetails user) {
        MenuCategory category = getOwnedCategory(request.mcId(), user);
        Menu savedMenu = menuRepository.save(Menu.builder()
                .menuCategory(category)
                .store(category.getStore())
                .menuName(request.menuName())
                .menuDescription(request.menuDescription())
                .price(request.price())
                .taxPrice(calculateTaxPrice(request.price()))
                .status(normalizeStatus(request.status()))
                .build());

        if (request.options() != null) {
            request.options().forEach(option -> saveParentOption(
                    savedMenu.getMenuId(), option.optionName(), option.isRequired(), option.children()));
        }
        if (hasFile(img)) {
            savedMenu.changeImage(imgUploadManager.saveMenuPic(savedMenu.getMenuId(), img));
        }
    }

    @Transactional
    public void createMenuOptions(Long menuId, List<MenuOptionDto> optionRequests, JwtUserDetails user) {
        getOwnedMenu(menuId, user);

        // 기존 부모 옵션은 반복문 안에서 하나씩 조회하지 않고 한 번에 가져온다.
        Set<Long> parentIds = optionRequests.stream()
                .map(MenuOptionDto::parentId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        Map<Long, MenuOption> parents = menuOptionRepository.findAllById(parentIds).stream()
                .filter(option -> option.getMenuId().equals(menuId) && option.getParent() == null
                        && !option.isDeleted())
                .collect(Collectors.toMap(MenuOption::getMoId, Function.identity()));

        for (MenuOptionDto optionRequest : optionRequests) {
            if (optionRequest.parentId() == null) {
                saveParentOption(menuId, optionRequest.optionName(), optionRequest.isRequired(),
                        optionRequest.children());
                continue;
            }

            MenuOption parent = parents.get(optionRequest.parentId());
            boolean hasChildren = optionRequest.children() != null && !optionRequest.children().isEmpty();
            if (parent == null || hasChildren) {
                throw new BusinessException(ErrorCode.INVALID_MENU_OPTION);
            }
            menuOptionRepository.save(
                    toChildOption(menuId, parent, optionRequest.optionName(), optionRequest.optionPrice()));
        }
    }

    // 부모 옵션을 저장한 뒤 자식 옵션을 저장한다. 부모 옵션의 가격은 항상 0이다.
    private void saveParentOption(Long menuId, String optionName, boolean isRequired,
                                  List<MenuOptionChildDto> children) {
        MenuOption parent = menuOptionRepository.save(MenuOption.builder()
                .menuId(menuId)
                .optionName(optionName)
                .optionPrice(0)
                .taxPrice(calculateTaxPrice(0))
                .isRequired(isRequired)
                .build());
        if (children == null || children.isEmpty()) {
            return;
        }
        menuOptionRepository.saveAll(children.stream()
                .map(child -> toChildOption(menuId, parent, child.optionName(), child.optionPrice()))
                .toList());
    }

    private MenuOption toChildOption(Long menuId, MenuOption parent, String optionName, Integer optionPrice) {
        return MenuOption.builder()
                .menuId(menuId)
                .parent(parent)
                .optionName(optionName)
                .optionPrice(optionPrice)
                .taxPrice(calculateTaxPrice(optionPrice))
                .isRequired(false)
                .build();
    }

    // PUT
    @Transactional
    public void updateMenu(MultipartFile img, MenuPutReq request, JwtUserDetails user) {
        Menu menu = getOwnedMenu(request.menuId(), user);
        MenuCategory category = getOwnedCategory(request.mcId(), user);
        EnumMenuStatus status = normalizeStatus(request.status());

        menu.update(category, request.menuName(), request.menuDescription(), request.price(),
                calculateTaxPrice(request.price()), status);
        if (EnumMenuStatus.HIDDEN.equals(status)) {
            cartService.deleteCartsByMenuIds(List.of(menu.getMenuId()));
        }
        if (hasFile(img)) {
            String oldImage = menu.getMenuImage();
            menu.changeImage(imgUploadManager.saveMenuPic(menu.getMenuId(), img));
            if (oldImage != null && !oldImage.isBlank()) {
                // 롤백되면 기존 이미지가 남아야 하므로 커밋 이후에 지운다.
                Long menuId = menu.getMenuId();
                runAfterCommit(() -> deleteMenuImage(menuId, oldImage));
            }
        }
    }

    @Transactional
    public void updateMenuOption(Long moId, MenuOptionPutReq request, JwtUserDetails user) {
        verifyOwnerUser(user);
        MenuOption option = menuOptionRepository.findById(moId)
                .orElseThrow(() -> new BusinessException(ErrorCode.INVALID_MENU_OPTION));
        // 메뉴 검증 에러가 옵션 검증 에러보다 우선한다.
        getOwnedMenu(option.getMenuId(), user);
        if (option.isDeleted()) {
            throw new BusinessException(ErrorCode.INVALID_MENU_OPTION);
        }

        boolean isParent = option.getParent() == null;
        if (isParent && request.isRequired() == null) {
            throw new BusinessException(ErrorCode.INVALID_MENU_OPTION);
        }

        int optionPrice = isParent ? 0 : request.optionPrice();
        option.updateOption(
                request.optionName(),
                optionPrice,
                calculateTaxPrice(optionPrice),
                isParent && request.isRequired()
        );
    }

    private void deleteMenuImage(Long menuId, String fileName) {
        Path menuDirectory = Paths.get(constFile.getUploadDirectory(), constFile.getMenuPic(), menuId.toString())
                .toAbsolutePath().normalize();
        Path imagePath = menuDirectory.resolve(fileName).normalize();
        if (imagePath.startsWith(menuDirectory)) {
            new File(imagePath.toString()).delete();
        }
    }

    // PATCH
    @Transactional
    public void updateMenuCategory(MenuCategoryPatchReq request, JwtUserDetails user) {
        MenuCategory category = getOwnedCategory(request.mcId(), user);
        category.changeCategoryName(request.categoryName());
    }

    @Transactional
    public void updateMenuCategoryOrder(List<MenuCategoryOrderPatchReq> requests, JwtUserDetails user) {
        Store ownerStore = getOwnerStore(user);

        List<MenuCategory> categories = findStoreCategories(ownerStore.getStoreId());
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
                .collect(Collectors.toMap(MenuCategory::getMcId, Function.identity()));
        requests.forEach(request -> categoriesById.get(request.mcId()).changeSortOrder(request.sortOrder()));
    }

    @Transactional
    public void updateMenuStatus(MenuStatusPatchReq request, JwtUserDetails user) {
        Menu menu = getOwnedMenu(request.menuId(), user);

        // 삭제는 DELETE API로만 가능하다. (DELETED 요청은 normalizeStatus에서 거부된다)
        switch (normalizeStatus(request.status())) {
            case ON_SALE -> menu.putOnSale();
            case SOLD_OUT -> menu.soldOut();
            case HIDDEN -> {
                menu.hide();
                cartService.deleteCartsByMenuIds(List.of(menu.getMenuId()));
            }
        }
    }

    // DELETE
    // 모든 삭제 API는 사용자(OWNER) 검증을 가장 먼저 수행한다.
    // 요청 중 하나라도 존재하지 않거나 본인 가게 소유가 아니면 전체를 롤백한다.

    // 카테고리 삭제: 소속 메뉴는 숨김 처리하고 카테고리 연결(FK)을 끊은 뒤, 카테고리를 실제 삭제한다.
    @Transactional
    public void deleteMenuCategories(List<Long> mcIds, JwtUserDetails user) {
        Store ownerStore = getOwnerStore(user);
        Set<Long> ids = distinctIds(mcIds, ErrorCode.INVALID_MENU_CATEGORY);
        List<MenuCategory> categories = getOwnedCategories(ids, ownerStore);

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
        Store ownerStore = getOwnerStore(user);
        Set<Long> ids = distinctIds(menuIds, ErrorCode.INVALID_MENU_UPDATE);

        List<Menu> menus = menuRepository.findAllWithStoreByMenuIdInAndStatusNot(ids, EnumMenuStatus.DELETED);
        verifyAllOwned(menus, ids.size(), Menu::getStore, ownerStore, ErrorCode.MENU_NOT_FOUND);

        softDeleteMenus(menus);
    }

    // 옵션 삭제: parent를 삭제하면 child도 함께 삭제하고, child만 삭제하면 해당 child만 삭제한다.
    @Transactional
    public void deleteMenuOptions(Long menuId, List<Long> moIds, JwtUserDetails user) {
        getOwnedMenu(menuId, user);
        Set<Long> ids = distinctIds(moIds, ErrorCode.INVALID_MENU_OPTION);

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
        // 트랜잭션이 롤백되면 이미지가 사라지지 않도록 커밋 이후에 파일을 지운다.
        runAfterCommit(() -> imageMenuIds.forEach(imgUploadManager::removeMenuDirectory));
    }

    // 요청 ids의 빈 값과 null 항목을 검증하고 중복을 제거한다.
    private Set<Long> distinctIds(List<Long> ids, ErrorCode errorCode) {
        if (ids.isEmpty() || ids.stream().anyMatch(Objects::isNull)) {
            throw new BusinessException(errorCode);
        }
        return new LinkedHashSet<>(ids);
    }

    // 공통
    // 검증 순서: 로그인/권한 → 가게 → 메뉴/카테고리 → 옵션. 상위 검증의 에러 코드가 우선한다.
    private void verifyOwnerUser(JwtUserDetails user) {
        if (user == null || !EnumUserRole.OWNER.equals(user.getRole())) {
            throw new BusinessException(ErrorCode.ACCESS_DENIED);
        }
    }

    private void verifyStoreOwner(Long storeId, JwtUserDetails user) {
        verifyOwnerUser(user);
        if (!storeRepository.existsByStoreIdAndUser_UserId(storeId, user.getUserId())) {
            throw new BusinessException(ErrorCode.ACCESS_DENIED);
        }
    }

    private void verifyStoreExists(Long storeId) {
        if (!storeRepository.existsById(storeId)) {
            throw new BusinessException(ErrorCode.STORE_NOT_FOUND);
        }
    }

    private Store getOwnerStore(JwtUserDetails user) {
        verifyOwnerUser(user);
        return storeRepository.findByUser_UserId(user.getUserId())
                .orElseThrow(() -> new BusinessException(ErrorCode.STORE_NOT_FOUND));
    }

    private Menu getOwnedMenu(Long menuId, JwtUserDetails user) {
        verifyOwnerUser(user);
        Menu menu = menuRepository.findByMenuIdAndStatusIn(menuId, OWNER_VISIBLE_STATUSES)
                .orElseThrow(() -> new BusinessException(ErrorCode.MENU_NOT_FOUND));
        verifyStoreOwner(menu.getStore().getStoreId(), user);
        return menu;
    }

    private MenuCategory getOwnedCategory(Long mcId, JwtUserDetails user) {
        return getOwnedCategories(Set.of(mcId), getOwnerStore(user)).get(0);
    }

    private List<MenuCategory> getOwnedCategories(Set<Long> mcIds, Store ownerStore) {
        List<MenuCategory> categories = menuCategoryRepository.findAllById(mcIds);
        verifyAllOwned(categories, mcIds.size(), MenuCategory::getStore, ownerStore,
                ErrorCode.MENU_CATEGORY_NOT_FOUND);
        return categories;
    }

    // 하나라도 없으면 notFoundCode, 다른 가게의 것이 섞여 있으면 ACCESS_DENIED
    private <T> void verifyAllOwned(List<T> found, int requestedSize, Function<T, Store> storeOf,
                                    Store ownerStore, ErrorCode notFoundCode) {
        if (found.size() != requestedSize) {
            throw new BusinessException(notFoundCode);
        }
        boolean otherStore = found.stream()
                .anyMatch(item -> !storeOf.apply(item).getStoreId().equals(ownerStore.getStoreId()));
        if (otherStore) {
            throw new BusinessException(ErrorCode.ACCESS_DENIED);
        }
    }

    private List<MenuCategory> findStoreCategories(Long storeId) {
        return menuCategoryRepository.findAllByStore_StoreIdOrderBySortOrderAscMcIdAsc(storeId);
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

    private int calculateTaxPrice(Integer price) {
        return (int) Math.round(price * 0.1);
    }

    private boolean hasFile(MultipartFile file) {
        return file != null && !file.isEmpty();
    }

    private void runAfterCommit(Runnable task) {
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                task.run();
            }
        });
    }
}

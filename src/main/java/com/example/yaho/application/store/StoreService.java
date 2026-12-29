
package com.example.yaho.application.store;

import com.example.yaho.application.store.model.GetStoreDetailRes;
import com.example.yaho.application.store.model.GetStoreResOwner;
import com.example.yaho.application.store.model.GetStoreSalesReq;
import com.example.yaho.application.store.model.GetStoreSearchReq;
import com.example.yaho.application.store.model.PatchStoreOpenReq;
import com.example.yaho.application.store.model.PostStoreEventReq;
import com.example.yaho.application.store.model.PostStoreReq;
import com.example.yaho.application.user.UserRepository;
import com.example.yaho.configuration.exception.BusinessException;
import com.example.yaho.configuration.exception.ErrorCode;
import com.example.yaho.entity.Address;
import com.example.yaho.entity.store.Store;
import com.example.yaho.entity.user.Users;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class StoreService {

    private final StoreRepository storeRepository;
    private final UserRepository accountRepository;
    private final StoreMapper storeMapper;

    // 음식점 등록
    public void saveStore(PostStoreReq postStoreReq, Long userId) {

        Address address = Address.builder()
                .postcode(postStoreReq.getPostcode())
                .address(postStoreReq.getAddress())
                .addressDetail(postStoreReq.getAddressDetail())
                .build();

        Users user = accountRepository.getById(userId);

        Store store = Store.builder()
                .user(user)
                .storeName(postStoreReq.getStoreName())
                .storeDescription(postStoreReq.getStoreDescription())
                .storePhone(postStoreReq.getStorePhone())
                .address(address)
                .licenseNum(postStoreReq.getLicenseNum())
                .holidayNotice(postStoreReq.getHolidayNotice())
                .openDate(postStoreReq.getOpenDate())
                .build();

        try {
            storeRepository.save(store);
        } catch (DataIntegrityViolationException e) {
            String cause = e.getMostSpecificCause().getMessage();

            if (cause != null && cause.contains(Store.UK_STORE_USER)) {
                throw new BusinessException(ErrorCode.STORE_ALREADY_EXISTS);
            }

            throw e;
        }
    }

    // 가게 정보 조회
    public GetStoreResOwner getStoreInfo(Long userId) {

        Store store = storeRepository.findByUser_UserId(userId)
                .orElseThrow(() -> new IllegalArgumentException("가게 정보가 없습니다."));

        return GetStoreResOwner.builder()
                .storeId(store.getStoreId())
                .storeName(store.getStoreName())
                .storeDescription(store.getStoreDescription())
                .event(store.getEvent())
                .storePhone(store.getStorePhone())
                .address(store.getAddress())
                .openHours(store.getOpenHours())
                .closeHours(store.getCloseHours())
                .minOrderPrice(store.getMinOrderPrice())
                .deliveryFee(store.getDeliveryFee())
                .storeImage(store.getStoreImage())
                .licenseNum(store.getLicenseNum())
                .favoritesCount(store.getFavoritesCount())
                .storeScore(store.getStoreScore())
                .isOpen(store.isOpen())
                .isPickup(store.isPickup())
                .isCheck(store.getIsCheck())
                .build();
    }

    // 가게 정보 수정
    public void updateStoreInfo(PostStoreReq req, Long userId) {

        Store existingStore = storeRepository.findByUser_UserId(userId)
                .orElseThrow(() -> new IllegalArgumentException("가게 정보가 없습니다."));

        Address address = Address.builder()
                .postcode(req.getPostcode())
                .address(req.getAddress())
                .addressDetail(req.getAddressDetail())
                .build();

        Store updatedStore = Store.builder()
                .storeId(existingStore.getStoreId())
                .user(existingStore.getUser())
                .storeName(req.getStoreName())
                .storeDescription(req.getStoreDescription())
                .event(existingStore.getEvent())
                .storePhone(req.getStorePhone())
                .address(address)
                .openHours(existingStore.getOpenHours())
                .closeHours(existingStore.getCloseHours())
                .minOrderPrice(existingStore.getMinOrderPrice())
                .deliveryFee(existingStore.getDeliveryFee())
                .storeImage(existingStore.getStoreImage())
                .licenseNum(req.getLicenseNum())
                .favoritesCount(existingStore.getFavoritesCount())
                .storeScore(existingStore.getStoreScore())
                .isOpen(existingStore.isOpen())
                .isPickup(existingStore.isPickup())
                .holidayNotice(req.getHolidayNotice())
                .openDate(req.getOpenDate())
                .isCheck(existingStore.getIsCheck())
                .build();

        storeRepository.save(updatedStore);
    }

    // 이벤트 등록
    public void saveStoreEvent(PostStoreEventReq req, Long userId) {

        Store existingStore = storeRepository.findByUser_UserId(userId)
                .orElseThrow(() -> new IllegalArgumentException("가게 정보가 없습니다."));

        Store updatedStore = Store.builder()
                .storeId(existingStore.getStoreId())
                .user(existingStore.getUser())
                .storeName(existingStore.getStoreName())
                .storeDescription(existingStore.getStoreDescription())
                .event(req.getEvent())
                .storePhone(existingStore.getStorePhone())
                .address(existingStore.getAddress())
                .openHours(existingStore.getOpenHours())
                .closeHours(existingStore.getCloseHours())
                .minOrderPrice(existingStore.getMinOrderPrice())
                .deliveryFee(existingStore.getDeliveryFee())
                .storeImage(existingStore.getStoreImage())
                .licenseNum(existingStore.getLicenseNum())
                .favoritesCount(existingStore.getFavoritesCount())
                .storeScore(existingStore.getStoreScore())
                .isOpen(existingStore.isOpen())
                .isPickup(existingStore.isPickup())
                .holidayNotice(existingStore.getHolidayNotice())
                .openDate(existingStore.getOpenDate())
                .isCheck(existingStore.getIsCheck())
                .build();

        storeRepository.save(updatedStore);
    }

    // 이벤트 수정
    public void updateStoreEvent(PostStoreEventReq req, Long userId) {

        Store existingStore = storeRepository.findByUser_UserId(userId)
                .orElseThrow(() -> new IllegalArgumentException("가게 정보가 없습니다."));

        Store updatedStore = Store.builder()
                .storeId(existingStore.getStoreId())
                .user(existingStore.getUser())
                .storeName(existingStore.getStoreName())
                .storeDescription(existingStore.getStoreDescription())
                .event(req.getEvent())
                .storePhone(existingStore.getStorePhone())
                .address(existingStore.getAddress())
                .openHours(existingStore.getOpenHours())
                .closeHours(existingStore.getCloseHours())
                .minOrderPrice(existingStore.getMinOrderPrice())
                .deliveryFee(existingStore.getDeliveryFee())
                .storeImage(existingStore.getStoreImage())
                .licenseNum(existingStore.getLicenseNum())
                .favoritesCount(existingStore.getFavoritesCount())
                .storeScore(existingStore.getStoreScore())
                .isOpen(existingStore.isOpen())
                .isPickup(existingStore.isPickup())
                .holidayNotice(existingStore.getHolidayNotice())
                .openDate(existingStore.getOpenDate())
                .isCheck(existingStore.getIsCheck())
                .build();

        storeRepository.save(updatedStore);
    }

    // 가게 영업 상태 변경 (ON/OFF)
    public void updateStoreOpen(PatchStoreOpenReq req, Long userId) {

        if (req.getIsOpen() == null && req.getIsPickup() == null) {
            throw new IllegalArgumentException("영업 상태를 입력해주세요.");
        }

        Store existingStore = storeRepository.findByUser_UserId(userId)
                .orElseThrow(() -> new IllegalArgumentException("가게 정보가 없습니다."));

        Store updatedStore = Store.builder()
                .storeId(existingStore.getStoreId())
                .user(existingStore.getUser())
                .storeName(existingStore.getStoreName())
                .storeDescription(existingStore.getStoreDescription())
                .event(existingStore.getEvent())
                .storePhone(existingStore.getStorePhone())
                .address(existingStore.getAddress())
                .openHours(existingStore.getOpenHours())
                .closeHours(existingStore.getCloseHours())
                .minOrderPrice(existingStore.getMinOrderPrice())
                .deliveryFee(existingStore.getDeliveryFee())
                .storeImage(existingStore.getStoreImage())
                .licenseNum(existingStore.getLicenseNum())
                .favoritesCount(existingStore.getFavoritesCount())
                .storeScore(existingStore.getStoreScore())
                .isOpen(req.getIsOpen() == null ? existingStore.isOpen() : req.getIsOpen())
                .isPickup(req.getIsPickup() == null ? existingStore.isPickup() : req.getIsPickup())
                .holidayNotice(existingStore.getHolidayNotice())
                .openDate(existingStore.getOpenDate())
                .isCheck(existingStore.getIsCheck())
                .build();

        storeRepository.save(updatedStore);
    }

    // 가게 카테고리 조회
    public List<String> getCategories() {
        return storeMapper.getCategories();
    }

    // 음식점 검색
    public List<Map<String, Object>> searchStores(GetStoreSearchReq req) {

        if (req.getPage() == null || req.getPage() < 1) {
            req.setPage(1);
        }

        if (req.getSize() == null || req.getSize() < 1) {
            req.setSize(10);
        }

        if (req.getSize() > 100) {
            req.setSize(100);
        }

        if (req.getSort() == null
                || !(req.getSort().equals("name")
                || req.getSort().equals("review")
                || req.getSort().equals("score"))) {
            req.setSort("name");
        }

        return storeMapper.searchStores(req);
    }

    // 가게 상세 조회 (비로그인 가능)
    public GetStoreDetailRes getStoreDetail(Long storeId) {

        Store store = storeRepository.findById(storeId)
                .orElseThrow(() -> new IllegalArgumentException("가게 정보가 없습니다."));

        return GetStoreDetailRes.builder()
                .storeId(store.getStoreId())
                .storeName(store.getStoreName())
                .storeImage(store.getStoreImage())
                .address(store.getAddress())
                .storeDescription(store.getStoreDescription())
                .openHours(store.getOpenHours())
                .closeHours(store.getCloseHours())
                .storeScore(store.getStoreScore())
                .minOrderPrice(store.getMinOrderPrice())
                .deliveryFee(store.getDeliveryFee())
                .isOpen(store.isOpen())
                .isPickup(store.isPickup())
                .holidayNotice(store.getHolidayNotice())
                .openDate(store.getOpenDate())
                .licenseNum(store.getLicenseNum())
                .build();
    }

    // 가게 매출 조회 (본인 가게만 조회 가능)
    public List<Map<String, Object>> getStoreSales(
            Long storeId,
            Long userId,
            GetStoreSalesReq req
    ) {

        if (storeId == null) {
            throw new IllegalArgumentException("가게 ID가 필요합니다.");
        }

        if (userId == null) {
            throw new IllegalArgumentException("로그인 정보가 없습니다.");
        }

        if (!storeRepository.existsByStoreIdAndUser_UserId(storeId, userId)) {
            throw new IllegalArgumentException("본인 가게만 조회할 수 있습니다.");
        }

        if (req == null
                || req.getStartDate() == null
                || req.getEndDate() == null) {
            throw new IllegalArgumentException("조회 시작일과 종료일을 입력해주세요.");
        }

        if (req.getStartDate().isAfter(req.getEndDate())) {
            throw new IllegalArgumentException("시작일은 종료일보다 늦을 수 없습니다.");
        }

        if (!"DAILY".equals(req.getPeriod())
                && !"MONTHLY".equals(req.getPeriod())) {
            throw new IllegalArgumentException("조회 방식은 DAILY 또는 MONTHLY만 가능합니다.");
        }

        return storeMapper.getStoreSales(
                storeId,
                req.getStartDate(),
                req.getEndDate(),
                req.getPeriod()
        );
    }
}

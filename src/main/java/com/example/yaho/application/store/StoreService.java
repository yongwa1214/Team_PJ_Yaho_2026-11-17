package com.example.yaho.application.store;

import com.example.yaho.application.store.model.GetStoreSearchReq;
import com.example.yaho.application.store.model.PostStoreReq;
import com.example.yaho.application.store.model.PostStoreEventReq;
import com.example.yaho.application.store.model.PatchStoreOpenReq;
import com.example.yaho.application.user.UserRepository;
import com.example.yaho.entity.Address;
import com.example.yaho.entity.store.Store;
import com.example.yaho.entity.user.Users;
import lombok.RequiredArgsConstructor;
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
                .build();

        storeRepository.save(store);
    }

    // 가게 정보 조회
    public Store getStoreInfo(Long userId) {
        return storeRepository.findByUser_UserId(userId)
                .orElseThrow(() -> new IllegalArgumentException("가게 정보가 없습니다."));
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
                .isCheck(existingStore.getIsCheck())
                .build();

        storeRepository.save(updatedStore);
    }

    // 가게 영업 상태 변경 (ON/OFF)
    public void updateStoreOpen(PatchStoreOpenReq req, Long userId) {

        if (req.getIsOpen() == null) {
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
                .isOpen(req.getIsOpen())
                .isPickup(existingStore.isPickup())
                .isCheck(existingStore.getIsCheck())
                .build();

        storeRepository.save(updatedStore);
    }

    // 음식점 카테고리 조회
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
}
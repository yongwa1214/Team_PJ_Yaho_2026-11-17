package com.example.yaho.application.store;

import com.example.yaho.application.store.model.GetStoreSearchReq;
import com.example.yaho.application.store.model.PostStoreReq;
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
    private final UserRepository userRepository;
    private final StoreMapper storeMapper;

    // 음식점 등록
    public void saveStore(PostStoreReq postStoreReq, Long userId) {
        Address address = Address.builder()
                .postcode(postStoreReq.getPostcode())
                .address(postStoreReq.getAddress())
                .addressDetail(postStoreReq.getAddressDetail())
                .build();

        Users user = userRepository.getById(userId);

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

    // 음식점 카테고리 조회
    public List<String> getCategories() {
        return storeMapper.getCategories();
    }

    // 음식점 검색
    public List<Map<String, Object>> searchStores(GetStoreSearchReq req) {

        // 페이지 기본값
        if (req.getPage() == null || req.getPage() < 1) {
            req.setPage(1);
        }

        // 페이지당 조회 개수 기본값
        if (req.getSize() == null || req.getSize() < 1) {
            req.setSize(10);
        }

        // 최대 조회 개수 제한
        if (req.getSize() > 100) {
            req.setSize(100);
        }

        // 정렬 조건 검증
        if (req.getSort() == null
                || !(req.getSort().equals("name")
                || req.getSort().equals("review")
                || req.getSort().equals("score"))) {
            req.setSort("name");
        }

        return storeMapper.searchStores(req);
    }
}
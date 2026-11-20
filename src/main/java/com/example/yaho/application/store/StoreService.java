package com.example.yaho.application.store;


import com.example.yaho.application.store.model.PostStoreReq;
import com.example.yaho.application.user.UserRepository;
import com.example.yaho.entity.Address;
import com.example.yaho.entity.store.Store;
import com.example.yaho.entity.user.Users;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.User;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class StoreService {
    private final StoreRepository storeRepository ;
    private final UserRepository userRepository;
    private final StoreMapper storeMapper;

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


    public List<String> getCategories() {
        return storeMapper.getCategories();
    }


}

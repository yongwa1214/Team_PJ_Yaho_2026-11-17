package com.example.yaho.entity.store;


import com.example.yaho.entity.Address;
import com.example.yaho.entity.user.Users;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalTime;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Store {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long storeId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private Users user;

    @Column(length = 100, nullable = false)
    private String storeName;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String storeDescription;

    @Column(columnDefinition = "TEXT")
    private String event;

    @Column(length = 15, nullable = false)
    private String storePhone;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "postcode",
                    column = @Column(name = "store_postcode", length = 10, nullable = false)),
            @AttributeOverride(name = "address",
                    column = @Column(name = "store_address", length = 100, nullable = false)),
            @AttributeOverride(name = "addressDetail",
                    column = @Column(name = "store_address_detail", length = 255, nullable = false))
    })
    private Address address;

    private LocalTime openHours;

    private LocalTime closeHours;

    @Column(nullable = false)
    private Integer minOrderPrice;

    @Column(nullable = false)
    private Integer deliveryFee;

    @Column(length = 500, nullable = false)
    private String storeImage;

    @Column(length = 20, nullable = false)
    private String licenseNum;

    @Column(nullable = false)
    private Integer favoritesCount = 0;

    @Column(nullable = false, precision = 2, scale = 1)
    private BigDecimal storeScore = BigDecimal.ZERO;

    @Column(nullable = false)
    private boolean isOpen = false;

    @Column(nullable = false)
    private boolean isPickup = false;
}


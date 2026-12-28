
package com.example.yaho.entity.store;

import com.example.yaho.configuration.enumCode.model.store.EnumIsCheck;
import com.example.yaho.entity.Address;
import com.example.yaho.entity.user.Users;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Table(uniqueConstraints = @UniqueConstraint(
        name = Store.UK_STORE_USER,
        columnNames = "user_id"
))
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Store {

    public static final String UK_STORE_USER = "uk_store_user";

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

    @Column(length = 15, nullable = false, unique = true)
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

    @Builder.Default
    @Column(nullable = false)
    private Integer minOrderPrice = 0;

    @Builder.Default
    @Column(nullable = false)
    private Integer deliveryFee = 0;

    @Column(length = 500)
    private String storeImage;

    @Column(length = 20, nullable = false, unique = true)
    private String licenseNum;

    @Builder.Default
    @Column(nullable = false)
    private Integer favoritesCount = 0;

    @Builder.Default
    @Column(nullable = false, precision = 2, scale = 1)
    private BigDecimal storeScore = BigDecimal.ZERO;

    @Builder.Default
    @Column(nullable = false)
    private boolean isOpen = false;

    @Builder.Default
    @Column(nullable = false)
    private boolean isPickup = false;

    @Column(length = 100)
    private String holidayNotice;

    private LocalDate openDate;

    @Builder.Default
    @Column(nullable = false)
    private EnumIsCheck isCheck = EnumIsCheck.PENDDING;
}

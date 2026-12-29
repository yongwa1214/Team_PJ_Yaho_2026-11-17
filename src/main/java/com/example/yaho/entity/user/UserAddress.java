package com.example.yaho.entity.user;


import com.example.yaho.entity.Address;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(uniqueConstraints = @UniqueConstraint(
        name = "uk_user_address_user_id_address_name",
        columnNames = {"user_id", "address_name"}))
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserAddress {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long addressId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private Users user;

    @Embedded
    private Address address;

    // 사용자가 입력하는 주소 별칭
    @Column(name = "address_name", length = 20)
    private String addressName;


    @Builder.Default
    @Column(nullable = false)
    private boolean isDefault = false;

    @Column(nullable = false, insertable = false, updatable = false)
    private LocalDateTime usedAt;
}


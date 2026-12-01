package com.example.yaho.entity.user;


import com.example.yaho.entity.Address;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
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


    @Builder.Default
    @Column(nullable = false)
    private boolean isDefault = false;

    @Column(nullable = false, insertable = false, updatable = false)
    private LocalDateTime usedAt;
}


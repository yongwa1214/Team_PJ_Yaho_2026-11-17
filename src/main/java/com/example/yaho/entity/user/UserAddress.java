package com.example.yaho.entity.user;


import com.example.yaho.entity.Address;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
public class UserAddress {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long addressId;

    @Column(nullable = false)
    private Users userId;

    @Embedded
    private Address address;

    @Column(nullable = false)
    private boolean isDefault = false;

    @Column(nullable = false, insertable = false, updatable = false)
    private LocalDateTime usedAt;
}


package com.example.yaho.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.*;

@Embeddable
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Address {

    @Column(length = 10)
    private String postcode;

    @Column(length = 255)
    private String address;

    @Column(length = 255)
    private String addressDetail;
}

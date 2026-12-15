package com.example.yaho.entity.user;

import com.example.yaho.configuration.enumCode.model.user.EnumLoginType;
import com.example.yaho.configuration.enumCode.model.user.EnumUserRole;
import com.example.yaho.entity.UpdatedAt;
import jakarta.persistence.*;
import jakarta.persistence.Id;
import lombok.*;

/*
* PostgreSQL은... user가 예약어라서 테이블 생성을 못한다...
* */
@Entity
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Users extends UpdatedAt {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long userId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EnumUserRole role;

    @Column(nullable = false, length = 20)
    private String name;

    @Column(nullable = false, unique = true, length = 100)
    private String email;

    @Column(nullable = false, length = 100)
    private String password;

    @Column(nullable = false, unique = true, length = 15)
    private String phone;

    @Column(nullable = false)
    private Integer point;

    @Column(nullable = false)
    private Boolean status;

    @Column(nullable = false, length = 20)
    private EnumLoginType loginType;
}

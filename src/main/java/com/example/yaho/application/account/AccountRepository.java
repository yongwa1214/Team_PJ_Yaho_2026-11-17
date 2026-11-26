package com.example.yaho.application.account;

import com.example.yaho.entity.user.Users;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AccountRepository extends JpaRepository<Users, Long> {
}

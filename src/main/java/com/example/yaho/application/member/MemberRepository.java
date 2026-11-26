package com.example.yaho.application.member;

import com.example.yaho.entity.user.Users;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MemberRepository extends JpaRepository<Users, Long> {
}

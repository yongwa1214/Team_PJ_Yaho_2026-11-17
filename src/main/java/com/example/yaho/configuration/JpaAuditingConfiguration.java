package com.example.yaho.configuration;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;


/*
* CreatedAt, UpdatedAt이 자동으로 입력되게 하기 위한 클래스
* */
@Configuration
@EnableJpaAuditing
public class JpaAuditingConfiguration {}

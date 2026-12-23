package com.wzut.ems;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 工业设备运维工单管理系统启动类。
 *
 * <p>系统采用 Spring Boot 3 + MyBatis-Plus + Spring Security + JWT 实现，
 * 提供完整的认证、RBAC 权限管理与设备/工单业务功能。</p>
 */
@SpringBootApplication
@MapperScan("com.wzut.ems.mapper")
@EnableScheduling
public class EmsApplication {

    public static void main(String[] args) {
        SpringApplication.run(EmsApplication.class, args);
    }
}

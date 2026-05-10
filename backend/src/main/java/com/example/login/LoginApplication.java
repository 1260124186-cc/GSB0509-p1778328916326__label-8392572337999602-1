package com.example.login;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 登录系统启动类
 */
@SpringBootApplication
@MapperScan("com.example.login.mapper")
public class LoginApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(LoginApplication.class, args);
        System.out.println("\n========================================");
        System.out.println("登录系统启动成功!");
        System.out.println("API文档: http://localhost:8080");
        System.out.println("========================================\n");
    }
}

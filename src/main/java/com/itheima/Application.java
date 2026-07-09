package com.itheima;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.itheima.mapper")
public class Application {
    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
        System.out.println("========================================");
        System.out.println("  后端服务启动成功！");
        System.out.println("  API: http://localhost:8080");
        System.out.println("  H2 控制台: http://localhost:8080/h2-console");
        System.out.println("========================================");
    }
}
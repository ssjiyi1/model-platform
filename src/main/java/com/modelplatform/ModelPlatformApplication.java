package com.modelplatform;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 模型服务体验平台主启动类
 *
 * @author Model Platform Team
 * @version 1.0.0
 */
@SpringBootApplication
public class ModelPlatformApplication {

    public static void main(String[] args) {
        SpringApplication.run(ModelPlatformApplication.class, args);
        System.out.println("======================================");
        System.out.println("  模型服务体验平台启动成功!");
        System.out.println("  访问地址: http://localhost:8080");
        System.out.println("  H2控制台: http://localhost:8080/h2-console");
        System.out.println("======================================");
    }
}
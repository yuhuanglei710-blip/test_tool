package com.testtool;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 测试工具平台 - 中心后端启动类。
 * 团队共享部署，承载 system / quicklink / workbench / adb-meta 模块。
 */
@SpringBootApplication
@MapperScan("com.testtool.**.mapper")
public class TestToolApplication {

    public static void main(String[] args) {
        SpringApplication.run(TestToolApplication.class, args);
        System.out.println("""
                ----------------------------------------------------
                  测试工具平台 中心后端 启动成功
                  API 文档:  http://localhost:8080/doc.html
                ----------------------------------------------------""");
    }
}

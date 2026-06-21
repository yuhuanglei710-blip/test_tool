package com.testtool.agent;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 测试工具平台 - 本地代理。
 * 每位成员在自己电脑运行，仅监听 127.0.0.1:9527，封装 adb / bundletool 完成设备操作。
 */
@SpringBootApplication
public class AgentApplication {

    public static void main(String[] args) {
        SpringApplication.run(AgentApplication.class, args);
    }
}

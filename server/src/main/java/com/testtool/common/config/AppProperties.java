package com.testtool.common.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 业务自定义配置（test-tool.*）。
 */
@Data
@Component
@ConfigurationProperties(prefix = "test-tool")
public class AppProperties {

    private Jwt jwt = new Jwt();
    private Crypto crypto = new Crypto();

    @Data
    public static class Jwt {
        private String secret;
        private long expireMinutes = 720;
    }

    @Data
    public static class Crypto {
        private String aesKey;
    }
}

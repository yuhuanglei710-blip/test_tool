package com.testtool.agent.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 代理配置（agent.*）。
 */
@Data
@Component
@ConfigurationProperties(prefix = "agent")
public class AgentProperties {

    private String adbPath = "adb";
    private String bundletoolPath = "";
    private Bundletool bundletool = new Bundletool();
    private String storageDir = "./storage";
    private String centralBaseUrl = "http://localhost:8080";
    private boolean reportEnabled = false;
    private String allowedOrigins = "http://localhost:5173,http://127.0.0.1:5173";

    @Data
    public static class Bundletool {
        private boolean autoDownload = true;
        private String version = "1.18.3";
        private String downloadUrl =
                "https://github.com/google/bundletool/releases/download/{ver}/bundletool-all-{ver}.jar";
    }
}

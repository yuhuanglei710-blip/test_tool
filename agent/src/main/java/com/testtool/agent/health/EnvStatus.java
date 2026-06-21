package com.testtool.agent.health;

import lombok.Data;
import org.springframework.stereotype.Component;

/**
 * 环境自检结果，供 /health 返回，前端据此判断可用功能。
 */
@Data
@Component
public class EnvStatus {

    private boolean adbAvailable;
    private String adbVersion;
    private boolean bundletoolAvailable;
    private String bundletoolHint;
    private String javaVersion = System.getProperty("java.version");
}

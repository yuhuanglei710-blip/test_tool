package com.testtool.agent.health;

import com.testtool.agent.common.R;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 健康检查：前端用它探测本地代理是否在线，并获取环境能力。
 */
@RestController
@RequiredArgsConstructor
public class HealthController {

    private final EnvStatus envStatus;

    @GetMapping("/health")
    public R<EnvStatus> health() {
        return R.ok(envStatus);
    }
}

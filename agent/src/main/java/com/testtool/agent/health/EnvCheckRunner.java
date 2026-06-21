package com.testtool.agent.health;

import com.testtool.agent.common.CommandExecutor;
import com.testtool.agent.config.AgentProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.io.File;
import java.util.List;

/**
 * 启动时环境自检：检测 adb / bundletool，缺失项给出中文指引（不退出，便于装好后重启）。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class EnvCheckRunner implements ApplicationRunner {

    private final AgentProperties properties;
    private final CommandExecutor executor;
    private final EnvStatus envStatus;
    private final BundletoolInstaller bundletoolInstaller;

    @Override
    public void run(ApplicationArguments args) {
        log.info("==== 本地代理 环境自检 ====");

        // adb
        CommandExecutor.ExecResult adb = executor.exec(List.of(properties.getAdbPath(), "version"), 10);
        if (adb.isSuccess()) {
            String first = adb.getOutput().lines().findFirst().orElse("adb");
            envStatus.setAdbAvailable(true);
            envStatus.setAdbVersion(first);
            log.info("[OK]   adb: {}", first);
        } else {
            envStatus.setAdbAvailable(false);
            log.warn("[缺失] 未检测到 adb（adbPath={}）。设备相关功能不可用。", properties.getAdbPath());
            log.warn("       请安装 Android Platform Tools 并加入 PATH，或用 ADB_PATH 指定路径：");
            log.warn("       https://developer.android.com/tools/releases/platform-tools");
        }

        // bundletool：优先显式配置 → 已存在的本地 jar；都没有则后台异步下载（不阻塞启动）
        String bt = resolveBundletool();
        if (bt != null) {
            properties.setBundletoolPath(bt); // 回写，供 BundletoolService 使用
            envStatus.setBundletoolAvailable(true);
            log.info("[OK]   bundletool: {}", bt);
        } else {
            envStatus.setBundletoolAvailable(false);
            log.info("[..]   bundletool: 未找到，尝试后台自动下载（不影响代理启动）");
            bundletoolInstaller.downloadAsync();
        }

        log.info("==== 自检完成，代理监听 127.0.0.1:9527 ====");
    }

    /**
     * 解析已有的 bundletool jar 路径（不下载）：
     * 1) 显式配置 BUNDLETOOL_PATH 且文件存在；
     * 2) 否则按候选位置查找已下载的 jar（兼容 mvn spring-boot:run 与打包 jar 两种运行方式）。
     */
    private String resolveBundletool() {
        String configured = properties.getBundletoolPath();
        if (StringUtils.hasText(configured) && new File(configured).isFile()) {
            return new File(configured).getAbsolutePath();
        }
        List<String> candidates = List.of(
                "tools/bundletool.jar",          // cwd=agent（mvn spring-boot:run 或 start /D agent）
                "agent/tools/bundletool.jar",    // cwd=仓库根
                "../tools/bundletool.jar"         // cwd=agent/target 等
        );
        for (String c : candidates) {
            File f = new File(c);
            if (f.isFile()) {
                return f.getAbsolutePath();
            }
        }
        return null;
    }
}

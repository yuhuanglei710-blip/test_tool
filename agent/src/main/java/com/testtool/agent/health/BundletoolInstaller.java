package com.testtool.agent.health;

import com.testtool.agent.config.AgentProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.Duration;

/**
 * bundletool 自动下载器：仓库不内置 jar，检测不到时从官方/镜像地址下载到 tools/bundletool.jar。
 * 用 JDK 内置 HttpClient（跟随重定向 + 浏览器 UA + 重试），后台线程下载，不阻塞代理启动。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class BundletoolInstaller {

    private static final String UA =
            "Mozilla/5.0 (Windows NT 10.0; Win64; x64) test-tool-agent bundletool-fetcher";

    private final AgentProperties properties;
    private final EnvStatus envStatus;

    private Path targetPath() {
        return Paths.get("tools", "bundletool.jar").toAbsolutePath().normalize();
    }

    /** 返回已存在的 jar 路径（不下载），没有则返回 null */
    public String existingJar() {
        Path target = targetPath();
        if (Files.isRegularFile(target) && target.toFile().length() > 1_000_000) {
            return target.toString();
        }
        return null;
    }

    /**
     * 后台异步下载 bundletool。下载期间代理照常运行，完成后回写 EnvStatus，
     * 前端轮询 /health 时即可发现 AAB 转换可用。
     */
    public void downloadAsync() {
        AgentProperties.Bundletool cfg = properties.getBundletool();
        if (!cfg.isAutoDownload()) {
            envStatus.setBundletoolHint("未找到 bundletool 且自动下载已关闭（BUNDLETOOL_AUTO_DOWNLOAD=false）。");
            log.warn("[bundletool] 未找到且自动下载已关闭");
            return;
        }
        String url = cfg.getDownloadUrl().replace("{ver}", cfg.getVersion());
        envStatus.setBundletoolHint("正在后台下载 bundletool v" + cfg.getVersion() + "（约31MB），完成后 AAB 转换自动可用…");
        Thread t = new Thread(() -> doDownload(url), "bundletool-downloader");
        t.setDaemon(true);
        t.start();
    }

    private void doDownload(String url) {
        log.info("[bundletool] 后台下载开始 v{}：{}", properties.getBundletool().getVersion(), url);
        Path target = targetPath();
        int maxAttempts = 3;
        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            Path tmp = null;
            try {
                Files.createDirectories(target.getParent());
                tmp = Files.createTempFile(target.getParent(), "bundletool-", ".part");
                HttpClient client = HttpClient.newBuilder()
                        .followRedirects(HttpClient.Redirect.NORMAL)
                        .connectTimeout(Duration.ofSeconds(20))
                        .build();
                HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                        .header("User-Agent", UA)
                        .header("Accept", "*/*")
                        .timeout(Duration.ofMinutes(10))
                        .GET()
                        .build();
                HttpResponse<Path> resp = client.send(request, HttpResponse.BodyHandlers.ofFile(tmp));
                if (resp.statusCode() != 200) {
                    throw new IOException("HTTP " + resp.statusCode());
                }
                if (Files.size(tmp) < 1_000_000) {
                    throw new IOException("下载内容异常（过小）");
                }
                Files.move(tmp, target, StandardCopyOption.REPLACE_EXISTING);
                properties.setBundletoolPath(target.toString());
                envStatus.setBundletoolAvailable(true);
                envStatus.setBundletoolHint(null);
                log.info("[bundletool] 下载完成: {} ({} MB)，AAB 转换已可用", target, Files.size(target) / 1024 / 1024);
                return;
            } catch (Exception e) {
                cleanup(tmp);
                log.warn("[bundletool] 第 {}/{} 次下载失败: {}", attempt, maxAttempts, e.getMessage());
                if (attempt < maxAttempts) {
                    sleep(2000L * attempt);
                }
            }
        }
        envStatus.setBundletoolHint("bundletool 自动下载失败（网络受限？）。可联网后重启代理重试，或配置 BUNDLETOOL_URL 用镜像、BUNDLETOOL_PATH 指定本地 jar。AAB 转换暂不可用。");
        log.warn("[bundletool] 多次下载失败，AAB 转换暂不可用。来源={}，目标={}", url, target);
    }

    private void cleanup(Path tmp) {
        if (tmp != null) {
            try {
                Files.deleteIfExists(tmp);
            } catch (IOException ignore) {
                // 忽略清理失败
            }
        }
    }

    private void sleep(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}

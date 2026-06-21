package com.testtool.agent.adb;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.testtool.agent.adb.model.AppMeta;
import com.testtool.agent.common.CommandExecutor;
import com.testtool.agent.common.CommandExecutor.ExecResult;
import com.testtool.agent.config.AgentProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.dongliu.apk.parser.ApkFile;
import net.dongliu.apk.parser.bean.ApkMeta;
import net.dongliu.apk.parser.bean.IconFace;
import org.springframework.stereotype.Service;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.regex.Pattern;

/**
 * 应用名称/版本/图标懒加载：首次请求时 pull 设备上的 APK 解析一次，
 * 结果（含图标 PNG）按 serial+pkg 落盘缓存，之后同一设备同一包直接读缓存，
 * 代理重启也不丢——等价于一份持久化的 包名->应用信息 映射，無需额外引入数据库。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AppMetaService {

    private static final Pattern SAFE_KEY = Pattern.compile("^[A-Za-z0-9._:-]+$");
    private final ObjectMapper objectMapper = new ObjectMapper();

    private final CommandExecutor executor;
    private final AgentProperties properties;

    private Path cacheDir() {
        Path dir = Path.of(properties.getStorageDir(), "app-meta").toAbsolutePath().normalize();
        try {
            Files.createDirectories(dir);
        } catch (Exception ignored) {
        }
        return dir;
    }

    private String cacheKey(String serial, String pkg) {
        if (!SAFE_KEY.matcher(serial).matches() || !SAFE_KEY.matcher(pkg).matches()) {
            throw new IllegalArgumentException("非法的设备序列号或包名");
        }
        return serial.replace(":", "_") + "__" + pkg;
    }

    private Path metaFile(String serial, String pkg) {
        return cacheDir().resolve(cacheKey(serial, pkg) + ".json");
    }

    private Path iconFile(String serial, String pkg) {
        return cacheDir().resolve(cacheKey(serial, pkg) + ".png");
    }

    /** 获取应用名称/版本信息（命中缓存直接返回；未命中则 pull+解析一次后写缓存，永久复用）。 */
    public AppMeta getMeta(String serial, String pkg) {
        Path metaFile = metaFile(serial, pkg);
        if (Files.exists(metaFile)) {
            AppMeta cached = readCache(metaFile);
            if (cached != null) {
                return cached;
            }
        }
        AppMeta meta = new AppMeta();
        meta.setPackageName(pkg);
        Path apk = pullApk(serial, pkg);
        if (apk == null) {
            meta.setAppName(pkg);
            meta.setIconAvailable(false);
            writeCache(metaFile, meta);
            return meta;
        }
        try (ApkFile apkFile = new ApkFile(apk.toFile())) {
            ApkMeta apkMeta = apkFile.getApkMeta();
            meta.setAppName(label(apkMeta, pkg));
            if (apkMeta != null) {
                meta.setVersionName(apkMeta.getVersionName());
                meta.setVersionCode(apkMeta.getVersionCode());
                meta.setMinSdkVersion(apkMeta.getMinSdkVersion());
                meta.setTargetSdkVersion(apkMeta.getTargetSdkVersion());
            }

            byte[] iconData = extractIcon(apkFile);
            if (iconData != null) {
                Files.write(iconFile(serial, pkg), iconData);
                meta.setIconAvailable(true);
            } else {
                meta.setIconAvailable(false);
            }
        } catch (Exception e) {
            log.warn("解析 APK 失败 pkg={}: {}", pkg, e.getMessage());
            meta.setAppName(pkg);
            meta.setIconAvailable(false);
        } finally {
            try {
                Files.deleteIfExists(apk);
            } catch (Exception ignored) {
            }
        }
        writeCache(metaFile, meta);
        return meta;
    }

    private String label(ApkMeta apkMeta, String fallback) {
        if (apkMeta == null || apkMeta.getLabel() == null || apkMeta.getLabel().isBlank()) {
            return fallback;
        }
        return apkMeta.getLabel();
    }

    private AppMeta readCache(Path metaFile) {
        try {
            return objectMapper.readValue(metaFile.toFile(), AppMeta.class);
        } catch (Exception e) {
            return null;
        }
    }

    private void writeCache(Path metaFile, AppMeta meta) {
        try {
            objectMapper.writeValue(metaFile.toFile(), meta);
        } catch (Exception e) {
            log.warn("写入应用信息缓存失败: {}", e.getMessage());
        }
    }

    /** 读取缓存的图标 PNG 字节，不存在返回 null。 */
    public byte[] getIconBytes(String serial, String pkg) {
        Path f = iconFile(serial, pkg);
        if (!Files.exists(f)) {
            return null;
        }
        try {
            return Files.readAllBytes(f);
        } catch (Exception e) {
            return null;
        }
    }

    private byte[] extractIcon(ApkFile apkFile) {
        try {
            List<IconFace> icons = apkFile.getAllIcons();
            if (icons == null || icons.isEmpty()) {
                return null;
            }
            // 取最大尺寸的图标，显示效果更好
            IconFace best = icons.stream()
                    .max((a, b) -> Integer.compare(sizeOf(a), sizeOf(b)))
                    .orElse(icons.get(0));
            return best.getData();
        } catch (Exception e) {
            return null;
        }
    }

    private int sizeOf(IconFace icon) {
        try {
            return icon.getData() != null ? icon.getData().length : 0;
        } catch (Exception e) {
            return 0;
        }
    }

    /** pull 设备上某包的 base.apk 到临时文件，失败返回 null。 */
    private Path pullApk(String serial, String pkg) {
        ExecResult pathRes = executor.exec(
                List.of(properties.getAdbPath(), "-s", serial, "shell", "pm", "path", pkg), 15);
        if (!pathRes.isSuccess()) {
            return null;
        }
        String devicePath = pathRes.getOutput().lines()
                .map(String::trim)
                .filter(l -> l.startsWith("package:"))
                .map(l -> l.substring("package:".length()))
                .findFirst()
                .orElse(null);
        if (devicePath == null || devicePath.isBlank()) {
            return null;
        }
        try {
            Path tmp = Files.createTempFile("appmeta-", ".apk");
            ExecResult pullRes = executor.exec(
                    List.of(properties.getAdbPath(), "-s", serial, "pull", devicePath, tmp.toString()), 60);
            if (!pullRes.isSuccess() || !Files.exists(tmp) || Files.size(tmp) == 0) {
                Files.deleteIfExists(tmp);
                return null;
            }
            return tmp;
        } catch (Exception e) {
            log.warn("pull APK 失败 pkg={}: {}", pkg, e.getMessage());
            return null;
        }
    }
}

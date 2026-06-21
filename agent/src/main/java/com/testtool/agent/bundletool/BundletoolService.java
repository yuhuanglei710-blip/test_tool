package com.testtool.agent.bundletool;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.type.CollectionType;
import com.testtool.agent.common.CommandExecutor;
import com.testtool.agent.common.CommandExecutor.ExecResult;
import com.testtool.agent.config.AgentProperties;
import com.testtool.agent.health.EnvStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.dongliu.apk.parser.ApkFile;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/**
 * 基于 bundletool 的 AAB → APK 转换。产物可由用户自选存储目录，永久保留；
 * 用 manifest.json 记录 路径↔包名 映射，扫描即按 manifest 校验文件是否仍存在，
 * 文件已不存在的条目直接从 manifest 中剔除（而非仅标记失效）。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class BundletoolService {

    private final AgentProperties properties;
    private final CommandExecutor executor;
    private final EnvStatus envStatus;
    private final ObjectMapper objectMapper = new ObjectMapper();

    private Path defaultOutputDir() throws IOException {
        Path dir = Paths.get(properties.getStorageDir(), "aab-output");
        Files.createDirectories(dir);
        return dir;
    }

    private Path manifestFile() throws IOException {
        return defaultOutputDir().resolve("manifest.json");
    }

    private String javaBin() {
        return Paths.get(System.getProperty("java.home"), "bin", "java").toString();
    }

    /** AAB → 通用 APK（universal）。outputDir 为空时使用默认目录。 */
    public ConvertRecord convertToUniversalApk(MultipartFile aab, String outputDir) throws IOException {
        if (!envStatus.isBundletoolAvailable()) {
            throw new IllegalStateException(envStatus.getBundletoolHint() != null
                    ? envStatus.getBundletoolHint()
                    : "未配置 bundletool，无法转换 AAB。请用 BUNDLETOOL_PATH 指定 bundletool jar 路径");
        }
        Path targetDir = resolveTargetDir(outputDir);
        String base = sanitizeBase(aab.getOriginalFilename());
        Path tmpAab = Files.createTempFile("aab-", "-" + base + ".aab");
        Path tmpApks = Files.createTempFile("apks-", "-" + base + ".apks");
        Files.deleteIfExists(tmpApks); // bundletool 要求输出文件不存在
        try {
            try (InputStream in = aab.getInputStream()) {
                Files.copy(in, tmpAab, StandardCopyOption.REPLACE_EXISTING);
            }
            ExecResult r = executor.exec(List.of(
                    javaBin(), "-jar", properties.getBundletoolPath(),
                    "build-apks",
                    "--bundle=" + tmpAab,
                    "--output=" + tmpApks,
                    "--mode=universal"), 300);
            if (!r.isSuccess() || !tmpApks.toFile().isFile()) {
                throw new IllegalStateException("bundletool 转换失败: " + cleanOutput(r.getOutput()));
            }
            // .apks 是 zip，提取 universal.apk
            Path outApk = targetDir.resolve(base + "-universal.apk");
            extractUniversalApk(tmpApks, outApk);
            log.info("AAB 转换完成: {}", outApk);

            ConvertRecord rec = new ConvertRecord();
            File f = outApk.toFile();
            rec.setFileName(f.getName());
            rec.setSize(f.length());
            rec.setConvertTime(f.lastModified());
            rec.setPath(f.getAbsolutePath());
            rec.setPackageName(parsePackageName(f));

            List<ConvertRecord> manifest = readManifest();
            manifest.removeIf(m -> m.getPath().equals(rec.getPath()));
            manifest.add(rec);
            writeManifest(manifest);
            return rec;
        } finally {
            Files.deleteIfExists(tmpAab);
            Files.deleteIfExists(tmpApks);
        }
    }

    private Path resolveTargetDir(String outputDir) throws IOException {
        if (outputDir == null || outputDir.isBlank()) {
            return defaultOutputDir();
        }
        Path dir = Paths.get(outputDir.trim());
        try {
            Files.createDirectories(dir);
        } catch (Exception e) {
            throw new IllegalArgumentException("存储目录无效或不可写: " + outputDir);
        }
        if (!Files.isDirectory(dir)) {
            throw new IllegalArgumentException("存储目录无效: " + outputDir);
        }
        return dir;
    }

    private String parsePackageName(File apk) {
        try (ApkFile apkFile = new ApkFile(apk)) {
            return apkFile.getApkMeta() != null ? apkFile.getApkMeta().getPackageName() : null;
        } catch (Exception e) {
            log.warn("解析 APK 包名失败: {}", e.getMessage());
            return null;
        }
    }

    private void extractUniversalApk(Path apksZip, Path target) throws IOException {
        try (ZipFile zip = new ZipFile(apksZip.toFile())) {
            ZipEntry entry = zip.getEntry("universal.apk");
            if (entry == null) {
                throw new IllegalStateException(".apks 中未找到 universal.apk");
            }
            try (InputStream in = zip.getInputStream(entry)) {
                Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
            }
        }
    }

    /** 按 manifest 扫描：文件已不存在的条目直接剔除并落盘，返回当前仍有效的记录。 */
    public List<ConvertRecord> history() throws IOException {
        List<ConvertRecord> manifest = readManifest();
        List<ConvertRecord> valid = new ArrayList<>();
        boolean changed = false;
        for (ConvertRecord rec : manifest) {
            if (rec.getPath() != null && new File(rec.getPath()).isFile()) {
                valid.add(rec);
            } else {
                changed = true;
            }
        }
        if (changed) {
            writeManifest(valid);
        }
        valid.sort(Comparator.comparingLong(ConvertRecord::getConvertTime).reversed());
        return valid;
    }

    /** 删除产物文件并从 manifest 中移除对应条目；path 必须是 manifest 中已记录的路径。 */
    public void delete(String path) throws IOException {
        List<ConvertRecord> manifest = readManifest();
        ConvertRecord target = manifest.stream()
                .filter(m -> m.getPath().equals(path))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("未找到该转换记录"));
        Files.deleteIfExists(Paths.get(target.getPath()));
        manifest.remove(target);
        writeManifest(manifest);
    }

    /** 校验路径是否为 manifest 中已记录的产物，避免下载/安装接口被用作任意文件读取。 */
    public String resolveKnownPath(String path) throws IOException {
        boolean known = readManifest().stream().anyMatch(m -> m.getPath().equals(path));
        if (!known || !new File(path).isFile()) {
            throw new IllegalArgumentException("产物文件不存在或不在记录中");
        }
        return path;
    }

    private List<ConvertRecord> readManifest() throws IOException {
        Path file = manifestFile();
        if (!Files.isRegularFile(file)) {
            return new ArrayList<>();
        }
        try {
            CollectionType type = objectMapper.getTypeFactory()
                    .constructCollectionType(ArrayList.class, ConvertRecord.class);
            return objectMapper.readValue(file.toFile(), type);
        } catch (Exception e) {
            log.warn("读取 AAB 转换 manifest 失败，视为空: {}", e.getMessage());
            return new ArrayList<>();
        }
    }

    private void writeManifest(List<ConvertRecord> records) throws IOException {
        objectMapper.writeValue(manifestFile().toFile(), records);
    }

    /** 过滤 bundletool 在 JDK 较新版本上输出的 JVM 警告噪声，只保留真正的错误信息 */
    private String cleanOutput(String output) {
        if (output == null) {
            return "";
        }
        String cleaned = output.lines()
                .filter(l -> !l.startsWith("WARNING:"))
                .filter(l -> !l.contains("sun.misc.Unsafe"))
                .filter(l -> !l.contains("Please consider reporting"))
                .reduce("", (a, b) -> a.isEmpty() ? b : a + "\n" + b)
                .trim();
        return cleaned.isEmpty() ? output.trim() : cleaned;
    }

    private String sanitizeBase(String name) {
        if (name == null || name.isBlank()) {
            return "bundle";
        }
        String base = new File(name).getName().replaceAll("\\.aab$", "");
        return base.replaceAll("[^A-Za-z0-9._-]", "_");
    }
}

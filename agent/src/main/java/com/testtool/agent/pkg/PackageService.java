package com.testtool.agent.pkg;

import com.testtool.agent.config.AgentProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * 本地安装包仓库：上传/列出/删除。文件落盘后即为索引，重启后扫描目录仍可查（永久保留，不自动清理）。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PackageService {

    private final AgentProperties properties;

    private Path repoDir() throws IOException {
        // 使用绝对路径，避免 MultipartFile 相对路径解析到容器临时目录
        Path dir = Paths.get(properties.getStorageDir(), "packages").toAbsolutePath().normalize();
        Files.createDirectories(dir);
        return dir;
    }

    /** 扫描仓库目录列出全部安装包 */
    public List<PackageInfo> list() throws IOException {
        File[] files = repoDir().toFile().listFiles(f -> f.isFile()
                && (f.getName().toLowerCase().endsWith(".apk") || f.getName().toLowerCase().endsWith(".aab")));
        List<PackageInfo> result = new ArrayList<>();
        if (files != null) {
            for (File f : files) {
                PackageInfo p = new PackageInfo();
                p.setFileName(f.getName());
                p.setType(f.getName().toLowerCase().endsWith(".aab") ? "AAB" : "APK");
                p.setSize(f.length());
                p.setLastModified(f.lastModified());
                p.setPath(f.getAbsolutePath());
                result.add(p);
            }
        }
        result.sort(Comparator.comparingLong(PackageInfo::getLastModified).reversed());
        return result;
    }

    /** 上传安装包入库 */
    public PackageInfo upload(MultipartFile file) throws IOException {
        String name = sanitize(file.getOriginalFilename());
        if (!name.toLowerCase().endsWith(".apk") && !name.toLowerCase().endsWith(".aab")) {
            throw new IllegalArgumentException("仅支持 .apk / .aab 文件");
        }
        Path target = repoDir().resolve(name);
        try (var in = file.getInputStream()) {
            Files.copy(in, target, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        }
        log.info("安装包入库: {}", target);
        PackageInfo p = new PackageInfo();
        p.setFileName(name);
        p.setType(name.toLowerCase().endsWith(".aab") ? "AAB" : "APK");
        p.setSize(target.toFile().length());
        p.setLastModified(target.toFile().lastModified());
        p.setPath(target.toAbsolutePath().toString());
        return p;
    }

    /** 删除仓库中的安装包 */
    public void delete(String fileName) throws IOException {
        String name = sanitize(fileName);
        Path target = repoDir().resolve(name);
        if (!target.toFile().isFile()) {
            throw new IllegalArgumentException("文件不存在");
        }
        Files.delete(target);
        log.info("删除安装包: {}", target);
    }

    /** 根据文件名解析仓库内绝对路径（供安装调用） */
    public String resolvePath(String fileName) throws IOException {
        Path target = repoDir().resolve(sanitize(fileName));
        if (!target.toFile().isFile()) {
            throw new IllegalArgumentException("文件不存在");
        }
        return target.toAbsolutePath().toString();
    }

    private String sanitize(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("文件名为空");
        }
        // 防目录穿越：仅取文件名部分并过滤
        String base = new File(name).getName();
        return base.replaceAll("[^A-Za-z0-9._-]", "_");
    }
}

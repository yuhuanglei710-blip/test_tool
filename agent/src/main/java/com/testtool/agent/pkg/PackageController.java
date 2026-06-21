package com.testtool.agent.pkg;

import com.testtool.agent.adb.AdbService;
import com.testtool.agent.common.R;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

/**
 * 本地安装包仓库接口：上传 / 列出 / 删除 / 下载 / 一键安装到设备。
 */
@RestController
@RequestMapping("/pkg")
@RequiredArgsConstructor
public class PackageController {

    private final PackageService packageService;
    private final AdbService adbService;

    @GetMapping("/list")
    public R<List<PackageInfo>> list() throws IOException {
        return R.ok(packageService.list());
    }

    @PostMapping("/upload")
    public R<PackageInfo> upload(@RequestParam("file") MultipartFile file) throws IOException {
        return R.ok(packageService.upload(file));
    }

    @DeleteMapping("/{fileName}")
    public R<Void> delete(@PathVariable String fileName) throws IOException {
        packageService.delete(fileName);
        return R.ok();
    }

    @GetMapping("/download/{fileName}")
    public ResponseEntity<FileSystemResource> download(@PathVariable String fileName) throws IOException {
        String path = packageService.resolvePath(fileName);
        FileSystemResource resource = new FileSystemResource(path);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileName + "\"")
                .body(resource);
    }

    /** 将仓库中的 APK 一键安装到指定设备 */
    @PostMapping("/install")
    public R<String> install(@RequestParam String serial, @RequestParam String fileName) throws IOException {
        String path = packageService.resolvePath(fileName);
        return R.ok(adbService.installFile(serial, path));
    }
}

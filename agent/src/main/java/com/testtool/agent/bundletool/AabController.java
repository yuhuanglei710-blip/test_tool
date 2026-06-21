package com.testtool.agent.bundletool;

import com.testtool.agent.adb.AdbService;
import com.testtool.agent.common.R;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.List;

/**
 * AAB 转换接口：上传 AAB → universal APK（可自选存储目录），历史记录，下载，一键安装到设备，删除。
 * 产物以绝对路径（path）为唯一标识，由 manifest.json 记录路径↔包名映射。
 */
@RestController
@RequestMapping("/aab")
@RequiredArgsConstructor
public class AabController {

    private final BundletoolService bundletoolService;
    private final AdbService adbService;

    @PostMapping("/convert")
    public R<ConvertRecord> convert(@RequestParam("file") MultipartFile file,
                                     @RequestParam(required = false) String outputDir) throws IOException {
        return R.ok(bundletoolService.convertToUniversalApk(file, outputDir));
    }

    @GetMapping("/history")
    public R<List<ConvertRecord>> history() throws IOException {
        return R.ok(bundletoolService.history());
    }

    @GetMapping("/download")
    public ResponseEntity<FileSystemResource> download(@RequestParam String path) throws IOException {
        String real = bundletoolService.resolveKnownPath(path);
        String fileName = new File(real).getName();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileName + "\"")
                .body(new FileSystemResource(real));
    }

    /** 转换产物一键安装到设备 */
    @PostMapping("/install")
    public R<String> install(@RequestParam String serial, @RequestParam String path) throws IOException {
        return R.ok(adbService.installFile(serial, bundletoolService.resolveKnownPath(path)));
    }

    @DeleteMapping("/output")
    public R<Void> delete(@RequestParam String path) throws IOException {
        bundletoolService.delete(path);
        return R.ok(null);
    }
}

package com.testtool.agent.adb;

import com.testtool.agent.adb.model.AppInfo;
import com.testtool.agent.adb.model.AppMeta;
import com.testtool.agent.adb.model.Device;
import com.testtool.agent.common.R;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * ADB 设备 / 应用操作接口（前端直连本机 127.0.0.1:9527 调用）。
 */
@RestController
@RequestMapping("/adb")
@RequiredArgsConstructor
public class AdbController {

    private final AdbService adbService;
    private final AppMetaService appMetaService;

    @GetMapping("/devices")
    public R<List<Device>> devices() {
        return R.ok(adbService.listDevices());
    }

    @GetMapping("/apps")
    public R<List<AppInfo>> apps(@RequestParam String serial,
                                 @RequestParam(defaultValue = "false") boolean includeSystem) {
        return R.ok(adbService.listApps(serial, includeSystem));
    }

    @GetMapping("/apps/meta")
    public R<AppMeta> appMeta(@RequestParam String serial, @RequestParam String pkg) {
        return R.ok(appMetaService.getMeta(serial, pkg));
    }

    @GetMapping("/apps/icon")
    public ResponseEntity<byte[]> appIcon(@RequestParam String serial, @RequestParam String pkg) {
        byte[] data = appMetaService.getIconBytes(serial, pkg);
        if (data == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_TYPE, MediaType.IMAGE_PNG_VALUE)
                .header(HttpHeaders.CACHE_CONTROL, "max-age=86400")
                .body(data);
    }

    @PostMapping("/install")
    public R<String> install(@RequestParam String serial,
                             @RequestParam("file") MultipartFile file) throws Exception {
        return R.ok(adbService.install(serial, file));
    }

    @PostMapping("/uninstall")
    public R<String> uninstall(@RequestParam String serial, @RequestParam String pkg) {
        return R.ok(adbService.uninstall(serial, pkg));
    }

    @PostMapping("/clear")
    public R<String> clear(@RequestParam String serial, @RequestParam String pkg) {
        return R.ok(adbService.clearData(serial, pkg));
    }

    @PostMapping("/start")
    public R<String> start(@RequestParam String serial, @RequestParam String pkg) {
        return R.ok(adbService.start(serial, pkg));
    }

    @PostMapping("/stop")
    public R<String> stop(@RequestParam String serial, @RequestParam String pkg) {
        return R.ok(adbService.forceStop(serial, pkg));
    }

    @GetMapping("/screenshot")
    public ResponseEntity<byte[]> screenshot(@RequestParam String serial) throws Exception {
        byte[] png = adbService.screenshot(serial);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_TYPE, MediaType.IMAGE_PNG_VALUE)
                .body(png);
    }

    @PostMapping("/connect")
    public R<String> connect(@RequestParam String address) {
        return R.ok(adbService.connect(address));
    }

    @PostMapping("/disconnect")
    public R<String> disconnect(@RequestParam String address) {
        return R.ok(adbService.disconnect(address));
    }
}

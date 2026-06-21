package com.testtool.agent.adb;

import com.testtool.agent.adb.model.AppInfo;
import com.testtool.agent.adb.model.Device;
import com.testtool.agent.common.CommandExecutor;
import com.testtool.agent.common.CommandExecutor.ExecResult;
import com.testtool.agent.config.AgentProperties;
import com.testtool.agent.health.EnvStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * adb 命令封装。所有命令以参数列表执行；serial / 包名做白名单校验防注入。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AdbService {

    private static final java.util.Set<String> KNOWN_STATUS = java.util.Set.of(
            "device", "offline", "unauthorized", "bootloader", "recovery", "sideload", "host", "no");
    private static final Pattern SAFE_SERIAL = Pattern.compile("^[A-Za-z0-9.:_-]+$");
    private static final Pattern SAFE_PKG = Pattern.compile("^[A-Za-z0-9._]+$");
    private static final Pattern SAFE_ADDR = Pattern.compile("^[A-Za-z0-9.\\-]+:\\d{1,5}$");

    private final CommandExecutor executor;
    private final AgentProperties properties;
    private final EnvStatus envStatus;

    private String adb() {
        return properties.getAdbPath();
    }

    private void ensureAdb() {
        if (!envStatus.isAdbAvailable()) {
            throw new IllegalStateException("未检测到 adb，请安装 Android Platform Tools 并加入 PATH 后重启代理");
        }
    }

    private void checkSerial(String serial) {
        if (serial == null || !SAFE_SERIAL.matcher(serial).matches()) {
            throw new IllegalArgumentException("非法的设备序列号");
        }
    }

    private void checkPkg(String pkg) {
        if (pkg == null || !SAFE_PKG.matcher(pkg).matches()) {
            throw new IllegalArgumentException("非法的包名");
        }
    }

    /** adb devices -l 解析设备列表，并补充型号/系统版本 */
    public List<Device> listDevices() {
        ensureAdb();
        ExecResult res = executor.exec(List.of(adb(), "devices", "-l"), 15);
        List<Device> devices = new ArrayList<>();
        for (String line : res.getOutput().lines().toList()) {
            line = line.trim();
            // 跳过空行、表头、以及 adb 守护进程启动提示（* daemon not running...）
            if (line.isEmpty() || line.startsWith("List of devices") || line.startsWith("*")
                    || line.contains("daemon")) {
                continue;
            }
            String[] parts = line.split("\\s+");
            if (parts.length < 2) {
                continue;
            }
            // 仅接受已知的设备状态，过滤其它噪声行
            if (!KNOWN_STATUS.contains(parts[1])) {
                continue;
            }
            Device d = new Device();
            d.setSerial(parts[0]);
            d.setStatus(parts[1]);
            d.setConnectType(parts[0].contains(":") ? "network" : "usb");
            for (String p : parts) {
                if (p.startsWith("model:")) {
                    d.setModel(p.substring("model:".length()));
                }
            }
            if ("device".equals(d.getStatus())) {
                d.setAndroidVersion(getProp(d.getSerial(), "ro.build.version.release"));
                if (d.getModel() == null) {
                    d.setModel(getProp(d.getSerial(), "ro.product.model"));
                }
            }
            devices.add(d);
        }
        return devices;
    }

    private String getProp(String serial, String prop) {
        ExecResult r = executor.exec(List.of(adb(), "-s", serial, "shell", "getprop", prop), 10);
        return r.isSuccess() ? r.getOutput().trim() : null;
    }

    /** 已安装应用列表。system=true 含系统应用 */
    public List<AppInfo> listApps(String serial, boolean includeSystem) {
        ensureAdb();
        checkSerial(serial);
        List<AppInfo> result = new ArrayList<>();
        // 第三方应用
        for (String pkg : packagesOf(serial, "-3")) {
            AppInfo a = new AppInfo();
            a.setPackageName(pkg);
            a.setSystem(false);
            result.add(a);
        }
        if (includeSystem) {
            for (String pkg : packagesOf(serial, "-s")) {
                AppInfo a = new AppInfo();
                a.setPackageName(pkg);
                a.setSystem(true);
                result.add(a);
            }
        }
        return result;
    }

    private List<String> packagesOf(String serial, String filter) {
        ExecResult r = executor.exec(List.of(adb(), "-s", serial, "shell", "pm", "list", "packages", filter), 20);
        List<String> pkgs = new ArrayList<>();
        for (String line : r.getOutput().lines().toList()) {
            line = line.trim();
            if (line.startsWith("package:")) {
                pkgs.add(line.substring("package:".length()).trim());
            }
        }
        return pkgs;
    }

    /** 安装 APK（上传文件落临时目录后 adb install -r） */
    public String install(String serial, MultipartFile file) throws Exception {
        ensureAdb();
        checkSerial(serial);
        Path tmp = Files.createTempFile("upload-", "-" + sanitizeName(file.getOriginalFilename()));
        try (var in = file.getInputStream()) {
            Files.copy(in, tmp, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        }
        try {
            ExecResult r = executor.exec(
                    List.of(adb(), "-s", serial, "install", "-r", tmp.toString()), 180);
            if (!r.isSuccess() || r.getOutput().contains("Failure")) {
                throw new IllegalStateException("安装失败: " + r.getOutput());
            }
            return r.getOutput();
        } finally {
            Files.deleteIfExists(tmp);
        }
    }

    /** 安装本地仓库中已有的 APK 文件路径 */
    public String installFile(String serial, String apkPath) {
        ensureAdb();
        checkSerial(serial);
        File f = new File(apkPath);
        if (!f.isFile()) {
            throw new IllegalArgumentException("文件不存在: " + apkPath);
        }
        ExecResult r = executor.exec(List.of(adb(), "-s", serial, "install", "-r", f.getAbsolutePath()), 180);
        if (!r.isSuccess() || r.getOutput().contains("Failure")) {
            throw new IllegalStateException("安装失败: " + r.getOutput());
        }
        return r.getOutput();
    }

    public String uninstall(String serial, String pkg) {
        ensureAdb();
        checkSerial(serial);
        checkPkg(pkg);
        return executor.exec(List.of(adb(), "-s", serial, "uninstall", pkg), 60).getOutput();
    }

    public String clearData(String serial, String pkg) {
        ensureAdb();
        checkSerial(serial);
        checkPkg(pkg);
        return executor.exec(List.of(adb(), "-s", serial, "shell", "pm", "clear", pkg), 30).getOutput();
    }

    public String start(String serial, String pkg) {
        ensureAdb();
        checkSerial(serial);
        checkPkg(pkg);
        return executor.exec(List.of(adb(), "-s", serial, "shell", "monkey", "-p", pkg,
                "-c", "android.intent.category.LAUNCHER", "1"), 30).getOutput();
    }

    public String forceStop(String serial, String pkg) {
        ensureAdb();
        checkSerial(serial);
        checkPkg(pkg);
        return executor.exec(List.of(adb(), "-s", serial, "shell", "am", "force-stop", pkg), 30).getOutput();
    }

    /** 截图，返回 PNG 字节 */
    public byte[] screenshot(String serial) throws Exception {
        ensureAdb();
        checkSerial(serial);
        Path out = Files.createTempFile("shot-", ".png");
        try {
            // exec-out 直出二进制更稳；这里用 screencap 写设备再 pull，兼容性更好
            executor.exec(List.of(adb(), "-s", serial, "shell", "screencap", "-p", "/sdcard/__shot.png"), 30);
            executor.exec(List.of(adb(), "-s", serial, "pull", "/sdcard/__shot.png", out.toString()), 30);
            executor.exec(List.of(adb(), "-s", serial, "shell", "rm", "/sdcard/__shot.png"), 10);
            return Files.readAllBytes(out);
        } finally {
            Files.deleteIfExists(out);
        }
    }

    public String connect(String address) {
        ensureAdb();
        if (address == null || !SAFE_ADDR.matcher(address).matches()) {
            throw new IllegalArgumentException("地址格式应为 IP:Port");
        }
        return executor.exec(List.of(adb(), "connect", address), 20).getOutput();
    }

    public String disconnect(String address) {
        ensureAdb();
        if (address == null || !SAFE_ADDR.matcher(address).matches()) {
            throw new IllegalArgumentException("地址格式应为 IP:Port");
        }
        return executor.exec(List.of(adb(), "disconnect", address), 20).getOutput();
    }

    private String sanitizeName(String name) {
        if (name == null) {
            return "app.apk";
        }
        return name.replaceAll("[^A-Za-z0-9._-]", "_");
    }
}

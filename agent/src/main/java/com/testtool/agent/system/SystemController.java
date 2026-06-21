package com.testtool.agent.system;

import com.testtool.agent.common.R;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import java.awt.Desktop;
import java.io.File;
import java.io.IOException;

/**
 * 本机系统交互：弹出原生目录选择窗口、在文件管理器中打开/定位文件。
 * 代理本身运行在用户桌面会话中，可直接拉起 Swing/Desktop 弹窗。
 */
@RestController
@RequestMapping("/system")
public class SystemController {

    @GetMapping("/choose-dir")
    public R<String> chooseDir(@RequestParam(required = false) String initial) {
        return R.ok(chooseDirectoryDialog(initial));
    }

    /** 在文件管理器中打开文件所在目录（若 path 为文件则定位选中该文件） */
    @PostMapping("/open-folder")
    public R<Void> openFolder(@RequestParam String path) throws IOException {
        File target = new File(path);
        File dir = target.isDirectory() ? target : target.getParentFile();
        if (dir == null || !dir.isDirectory()) {
            throw new IllegalArgumentException("目录不存在: " + path);
        }
        if (System.getProperty("os.name", "").toLowerCase().contains("win")) {
            if (target.isFile()) {
                new ProcessBuilder("explorer.exe", "/select,", target.getAbsolutePath()).start();
            } else {
                new ProcessBuilder("explorer.exe", dir.getAbsolutePath()).start();
            }
        } else {
            Desktop.getDesktop().open(dir);
        }
        return R.ok(null);
    }

    private String chooseDirectoryDialog(String initial) {
        final String[] result = new String[1];
        try {
            SwingUtilities.invokeAndWait(() -> {
                JFileChooser chooser = new JFileChooser();
                chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
                chooser.setDialogTitle("选择 APK 存储目录");
                if (initial != null && !initial.isBlank()) {
                    File f = new File(initial);
                    if (f.isDirectory()) {
                        chooser.setCurrentDirectory(f);
                    }
                }
                JFrame frame = new JFrame();
                frame.setAlwaysOnTop(true);
                int ret = chooser.showOpenDialog(frame);
                frame.dispose();
                if (ret == JFileChooser.APPROVE_OPTION) {
                    result[0] = chooser.getSelectedFile().getAbsolutePath();
                }
            });
        } catch (Exception e) {
            throw new IllegalStateException("打开目录选择窗口失败: " + e.getMessage());
        }
        return result[0];
    }
}

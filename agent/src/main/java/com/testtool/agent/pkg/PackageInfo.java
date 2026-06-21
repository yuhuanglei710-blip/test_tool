package com.testtool.agent.pkg;

import lombok.Data;

/**
 * 本地安装包仓库条目（直接由磁盘文件扫描得出，重启后仍可查）。
 */
@Data
public class PackageInfo {
    private String fileName;
    private String type;        // APK / AAB
    private long size;
    private long lastModified;  // epoch millis
    private String path;        // 绝对路径
}

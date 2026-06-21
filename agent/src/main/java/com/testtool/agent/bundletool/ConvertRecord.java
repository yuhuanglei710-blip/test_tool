package com.testtool.agent.bundletool;

import lombok.Data;

/**
 * AAB 转换记录（记录在 manifest.json 中，永久保留、重启可查；扫描时按文件是否仍存在做增删）。
 */
@Data
public class ConvertRecord {
    private String fileName;     // 产物 APK 文件名
    private String packageName;  // 产物 APK 的包名
    private long size;
    private long convertTime;    // epoch millis（产物文件修改时间）
    private String path;         // 绝对路径，用户可自选存储目录
}

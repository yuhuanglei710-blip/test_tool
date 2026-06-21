package com.testtool.agent.adb.model;

import lombok.Data;

/**
 * 应用名称/版本/图标信息（懒加载，按 serial+pkg 落盘缓存为 JSON）。
 */
@Data
public class AppMeta {
    private String packageName;
    private String appName;
    private String versionName;
    private Long versionCode;
    private String minSdkVersion;
    private String targetSdkVersion;
    private boolean iconAvailable;
}

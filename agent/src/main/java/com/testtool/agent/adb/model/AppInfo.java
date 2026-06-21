package com.testtool.agent.adb.model;

import lombok.Data;

/**
 * 设备上的应用。
 */
@Data
public class AppInfo {
    private String packageName;
    private boolean system;
}

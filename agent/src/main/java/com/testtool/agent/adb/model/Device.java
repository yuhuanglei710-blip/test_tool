package com.testtool.agent.adb.model;

import lombok.Data;

/**
 * ADB 设备。
 */
@Data
public class Device {
    private String serial;
    private String status;       // device / offline / unauthorized
    private String model;
    private String androidVersion;
    private String connectType;  // usb / network
}

package com.labreserve.backend.common.enums;

public enum DeviceStatus {
    
    AVAILABLE("AVAILABLE", "可用"),
    IN_USE("IN_USE", "使用中"),
    MAINTENANCE("MAINTENANCE", "维修中"),
    UNAVAILABLE("UNAVAILABLE", "不可用");
    
    private final String code;
    private final String desc;
    
    DeviceStatus(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }
    
    public String getCode() {
        return code;
    }
    
    public String getDesc() {
        return desc;
    }
    
    public static DeviceStatus fromCode(String code) {
        if (code == null) {
            return null;
        }
        for (DeviceStatus status : DeviceStatus.values()) {
            if (status.getCode().equals(code)) {
                return status;
            }
        }
        return null;
    }
}

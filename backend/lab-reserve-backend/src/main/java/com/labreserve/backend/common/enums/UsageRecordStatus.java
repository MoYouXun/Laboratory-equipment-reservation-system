package com.labreserve.backend.common.enums;

public enum UsageRecordStatus {
    
    IN_PROGRESS("IN_PROGRESS", "进行中"),
    COMPLETED("COMPLETED", "已完成");
    
    private final String code;
    private final String desc;
    
    UsageRecordStatus(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }
    
    public String getCode() {
        return code;
    }
    
    public String getDesc() {
        return desc;
    }
    
    public static UsageRecordStatus fromCode(String code) {
        if (code == null) {
            return null;
        }
        for (UsageRecordStatus status : UsageRecordStatus.values()) {
            if (status.getCode().equals(code)) {
                return status;
            }
        }
        return null;
    }
}

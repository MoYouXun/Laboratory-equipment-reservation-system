package com.labreserve.backend.common.enums;

public enum FaultReportStatus {
    
    PENDING("PENDING", "待处理"),
    PROCESSING("PROCESSING", "处理中"),
    COMPLETED("COMPLETED", "已完成");
    
    private final String code;
    private final String desc;
    
    FaultReportStatus(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }
    
    public String getCode() {
        return code;
    }
    
    public String getDesc() {
        return desc;
    }
    
    public static FaultReportStatus fromCode(String code) {
        if (code == null) {
            return null;
        }
        for (FaultReportStatus status : FaultReportStatus.values()) {
            if (status.getCode().equals(code)) {
                return status;
            }
        }
        return null;
    }
}

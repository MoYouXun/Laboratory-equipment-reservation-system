package com.labreserve.backend.common.enums;

public enum ReservationStatus {
    
    PENDING("PENDING", "待审核"),
    APPROVED("APPROVED", "已通过"),
    REJECTED("REJECTED", "已拒绝"),
    CANCELLED("CANCELLED", "已取消"),
    COMPLETED("COMPLETED", "已完成");
    
    private final String code;
    private final String desc;
    
    ReservationStatus(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }
    
    public String getCode() {
        return code;
    }
    
    public String getDesc() {
        return desc;
    }
    
    public static ReservationStatus fromCode(String code) {
        if (code == null) {
            return null;
        }
        for (ReservationStatus status : ReservationStatus.values()) {
            if (status.getCode().equals(code)) {
                return status;
            }
        }
        return null;
    }
}

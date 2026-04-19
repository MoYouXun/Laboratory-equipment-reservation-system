package com.labreserve.backend.dto;

import java.util.List;

public class FaultReportDTO {
    
    private Long userId;
    
    private Long deviceId;
    
    private String faultType;
    
    private String faultDesc;
    
    private List<String> faultImages;

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getDeviceId() {
        return deviceId;
    }

    public void setDeviceId(Long deviceId) {
        this.deviceId = deviceId;
    }

    public String getFaultType() {
        return faultType;
    }

    public void setFaultType(String faultType) {
        this.faultType = faultType;
    }

    public String getFaultDesc() {
        return faultDesc;
    }

    public void setFaultDesc(String faultDesc) {
        this.faultDesc = faultDesc;
    }

    public List<String> getFaultImages() {
        return faultImages;
    }

    public void setFaultImages(List<String> faultImages) {
        this.faultImages = faultImages;
    }
}

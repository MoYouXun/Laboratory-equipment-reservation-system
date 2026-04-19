package com.labreserve.backend.vo;

public class DeviceStatusStatisticsVO {
    
    private Long totalDevices;
    
    private Long availableDevices;
    
    private Long inUseDevices;
    
    private Long maintenanceDevices;

    public Long getTotalDevices() {
        return totalDevices;
    }

    public void setTotalDevices(Long totalDevices) {
        this.totalDevices = totalDevices;
    }

    public Long getAvailableDevices() {
        return availableDevices;
    }

    public void setAvailableDevices(Long availableDevices) {
        this.availableDevices = availableDevices;
    }

    public Long getInUseDevices() {
        return inUseDevices;
    }

    public void setInUseDevices(Long inUseDevices) {
        this.inUseDevices = inUseDevices;
    }

    public Long getMaintenanceDevices() {
        return maintenanceDevices;
    }

    public void setMaintenanceDevices(Long maintenanceDevices) {
        this.maintenanceDevices = maintenanceDevices;
    }
}

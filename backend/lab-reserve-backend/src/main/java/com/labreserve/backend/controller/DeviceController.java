package com.labreserve.backend.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.labreserve.backend.common.annotation.RequireRole;
import com.labreserve.backend.common.enums.DeviceStatus;
import com.labreserve.backend.common.result.Result;
import com.labreserve.backend.dto.DeviceDTO;
import com.labreserve.backend.dto.DeviceQueryDTO;
import com.labreserve.backend.entity.Device;
import com.labreserve.backend.service.DeviceService;
import com.labreserve.backend.vo.DeviceVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/device")
public class DeviceController {

    @Autowired
    private DeviceService deviceService;

    @GetMapping("/list")
    public Result<IPage<DeviceVO>> getDeviceList(DeviceQueryDTO queryDTO) {
        IPage<DeviceVO> page = deviceService.getDeviceList(queryDTO);
        return Result.success(page);
    }

    @GetMapping("/{id}")
    public Result<DeviceVO> getDeviceById(@PathVariable Long id) {
        DeviceVO deviceVO = deviceService.getDeviceById(id);
        return Result.success(deviceVO);
    }

    @PostMapping
    @RequireRole("ADMIN")
    public Result<Device> createDevice(@RequestBody DeviceDTO deviceDTO) {
        Device device = deviceService.createDevice(deviceDTO);
        return Result.success("设备创建成功", device);
    }

    @PutMapping("/{id}")
    @RequireRole("ADMIN")
    public Result<Device> updateDevice(@PathVariable Long id, @RequestBody DeviceDTO deviceDTO) {
        Device device = deviceService.updateDevice(id, deviceDTO);
        return Result.success("设备更新成功", device);
    }

    @DeleteMapping("/{id}")
    @RequireRole("ADMIN")
    public Result<Void> deleteDevice(@PathVariable Long id) {
        deviceService.deleteDevice(id);
        return Result.success();
    }

    @PutMapping("/{id}/status")
    @RequireRole("ADMIN")
    public Result<Void> updateDeviceStatus(@PathVariable Long id, @RequestParam String status) {
        deviceService.updateDeviceStatus(id, status);
        return Result.success();
    }

    @GetMapping("/status/list")
    public Result<DeviceStatus[]> getStatusList() {
        return Result.success(DeviceStatus.values());
    }
}

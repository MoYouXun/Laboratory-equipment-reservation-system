package com.labreserve.backend.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.labreserve.backend.dto.DeviceDTO;
import com.labreserve.backend.dto.DeviceQueryDTO;
import com.labreserve.backend.entity.Device;
import com.labreserve.backend.vo.DeviceVO;

import java.util.List;

public interface DeviceService {
    
    IPage<DeviceVO> getDeviceList(DeviceQueryDTO queryDTO);
    
    DeviceVO getDeviceById(Long id);
    
    Device getById(Long id);
    
    Device createDevice(DeviceDTO deviceDTO);
    
    Device updateDevice(Long id, DeviceDTO deviceDTO);
    
    boolean deleteDevice(Long id);
    
    boolean updateDeviceStatus(Long id, String status);
    
    boolean updateById(Device device);
    
    List<Device> list();
    
    List<Device> list(LambdaQueryWrapper<Device> wrapper);
}

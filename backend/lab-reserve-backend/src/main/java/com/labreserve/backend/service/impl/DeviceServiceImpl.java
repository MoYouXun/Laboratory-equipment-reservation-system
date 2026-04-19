package com.labreserve.backend.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.labreserve.backend.common.enums.DeviceStatus;
import com.labreserve.backend.common.exception.BusinessException;
import com.labreserve.backend.dto.DeviceDTO;
import com.labreserve.backend.dto.DeviceQueryDTO;
import com.labreserve.backend.entity.Device;
import com.labreserve.backend.entity.Reservation;
import com.labreserve.backend.mapper.DeviceMapper;
import com.labreserve.backend.mapper.ReservationMapper;
import com.labreserve.backend.service.DeviceService;
import com.labreserve.backend.service.ReservationService;
import com.labreserve.backend.vo.DeviceVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class DeviceServiceImpl extends ServiceImpl<DeviceMapper, Device> implements DeviceService {

    @Autowired
    private ReservationMapper reservationMapper;

    @Autowired
    @Lazy
    private ReservationService reservationService;

    @Override
    public IPage<DeviceVO> getDeviceList(DeviceQueryDTO queryDTO) {
        Page<Device> page = new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize());
        
        LambdaQueryWrapper<Device> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(queryDTO.getName() != null && !queryDTO.getName().isEmpty(), Device::getName, queryDTO.getName())
               .eq(queryDTO.getCategory() != null && !queryDTO.getCategory().isEmpty(), Device::getCategory, queryDTO.getCategory())
               .orderByDesc(Device::getCreateTime);
        
        IPage<Device> devicePage = this.page(page, wrapper);
        
        Page<DeviceVO> voPage = new Page<>(devicePage.getCurrent(), devicePage.getSize(), devicePage.getTotal());
        voPage.setRecords(devicePage.getRecords().stream().map(this::convertToVO).toList());
        
        if (queryDTO.getStatus() != null && !queryDTO.getStatus().isEmpty()) {
            voPage.setRecords(voPage.getRecords().stream()
                .filter(vo -> vo.getStatus().equals(queryDTO.getStatus()))
                .toList());
            voPage.setTotal(voPage.getRecords().size());
        }
        
        return voPage;
    }

    @Override
    public DeviceVO getDeviceById(Long id) {
        Device device = super.getById(id);
        if (device == null) {
            throw new BusinessException(404, "设备不存在");
        }
        return convertToVO(device);
    }

    @Override
    public Device getById(Long id) {
        return super.getById(id);
    }

    @Override
    public Device createDevice(DeviceDTO deviceDTO) {
        Device device = new Device();
        BeanUtils.copyProperties(deviceDTO, device);
        device.setStatus(DeviceStatus.AVAILABLE.getCode());
        this.save(device);
        return device;
    }

    @Override
    public Device updateDevice(Long id, DeviceDTO deviceDTO) {
        Device device = super.getById(id);
        if (device == null) {
            throw new RuntimeException("设备不存在");
        }
        BeanUtils.copyProperties(deviceDTO, device, "id", "createTime", "updateTime");
        this.updateById(device);
        return super.getById(id);
    }

    @Override
    public boolean deleteDevice(Long id) {
        return this.removeById(id);
    }

    @Override
    public boolean updateDeviceStatus(Long id, String status) {
        Device device = super.getById(id);
        if (device == null) {
            throw new RuntimeException("设备不存在");
        }
        device.setStatus(status);
        return super.updateById(device);
    }

    @Override
    public boolean updateById(Device device) {
        return super.updateById(device);
    }

    private DeviceVO convertToVO(Device device) {
        DeviceVO vo = new DeviceVO();
        BeanUtils.copyProperties(device, vo);
        
        DeviceStatus deviceStatus = DeviceStatus.fromCode(device.getStatus());
        if (deviceStatus != null) {
            vo.setStatusDesc(deviceStatus.getDesc());
        }
        
        String dynamicStatus = calculateDynamicStatus(device);
        vo.setStatus(dynamicStatus);
        DeviceStatus dynamicDeviceStatus = DeviceStatus.fromCode(dynamicStatus);
        if (dynamicDeviceStatus != null) {
            vo.setStatusDesc(dynamicDeviceStatus.getDesc());
        }
        
        return vo;
    }

    private String calculateDynamicStatus(Device device) {
        String baseStatus = device.getStatus();
        
        if ("MAINTENANCE".equals(baseStatus) || "UNAVAILABLE".equals(baseStatus)) {
            return baseStatus;
        }
        
        LocalDateTime now = LocalDateTime.now();
        int currentReservations = reservationMapper.countCurrentReservations(device.getId(), now);
        
        if (currentReservations > 0) {
            return "IN_USE";
        } else {
            return "AVAILABLE";
        }
    }

    @Override
    public List<Device> list() {
        return super.list();
    }

    @Override
    public List<Device> list(LambdaQueryWrapper<Device> wrapper) {
        return super.list(wrapper);
    }
}

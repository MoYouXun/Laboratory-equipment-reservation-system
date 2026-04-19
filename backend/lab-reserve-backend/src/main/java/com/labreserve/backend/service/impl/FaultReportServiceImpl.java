package com.labreserve.backend.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.labreserve.backend.common.enums.FaultReportStatus;
import com.labreserve.backend.common.exception.BusinessException;
import com.labreserve.backend.common.utils.UserContext;
import com.labreserve.backend.dto.FaultReportDTO;
import com.labreserve.backend.dto.FaultReportQueryDTO;
import com.labreserve.backend.entity.Device;
import com.labreserve.backend.entity.FaultReport;
import com.labreserve.backend.mapper.FaultReportMapper;
import com.labreserve.backend.service.DeviceService;
import com.labreserve.backend.service.FaultReportService;
import com.labreserve.backend.vo.FaultReportVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class FaultReportServiceImpl extends ServiceImpl<FaultReportMapper, FaultReport> implements FaultReportService {

    @Autowired
    private DeviceService deviceService;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public FaultReport createFaultReport(FaultReportDTO faultReportDTO) {
        Device device = deviceService.getById(faultReportDTO.getDeviceId());
        if (device == null) {
            throw new BusinessException(404, "设备不存在");
        }

        FaultReport faultReport = new FaultReport();
        BeanUtils.copyProperties(faultReportDTO, faultReport);
        faultReport.setStatus(FaultReportStatus.PENDING.getCode());
        
        if (faultReportDTO.getFaultImages() != null && !faultReportDTO.getFaultImages().isEmpty()) {
            try {
                faultReport.setFaultImages(objectMapper.writeValueAsString(faultReportDTO.getFaultImages()));
            } catch (JsonProcessingException e) {
                throw new BusinessException(500, "图片信息序列化失败");
            }
        }
        
        this.save(faultReport);
        
        device.setStatus("MAINTENANCE");
        deviceService.updateDeviceStatus(device.getId(), device.getStatus());
        
        return faultReport;
    }

    @Override
    public IPage<FaultReportVO> getFaultReportList(FaultReportQueryDTO queryDTO) {
        Page<FaultReport> page = new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize());

        LambdaQueryWrapper<FaultReport> wrapper = new LambdaQueryWrapper<>();
        
        if (!UserContext.isAdminOrMaintainer() && queryDTO.getUserId() == null) {
            Long currentUserId = UserContext.getCurrentUserId();
            if (currentUserId != null) {
                wrapper.eq(FaultReport::getUserId, currentUserId);
            }
        } else {
            wrapper.eq(queryDTO.getUserId() != null, FaultReport::getUserId, queryDTO.getUserId());
        }
        
        wrapper.eq(queryDTO.getDeviceId() != null, FaultReport::getDeviceId, queryDTO.getDeviceId())
               .eq(queryDTO.getStatus() != null && !queryDTO.getStatus().isEmpty(), FaultReport::getStatus, queryDTO.getStatus())
               .orderByDesc(FaultReport::getCreateTime);

        IPage<FaultReport> reportPage = this.page(page, wrapper);

        Page<FaultReportVO> voPage = new Page<>(reportPage.getCurrent(), reportPage.getSize(), reportPage.getTotal());
        voPage.setRecords(reportPage.getRecords().stream().map(this::convertToVO).toList());

        return voPage;
    }

    @Override
    public FaultReportVO getFaultReportById(Long id) {
        FaultReport faultReport = this.getById(id);
        if (faultReport == null) {
            throw new BusinessException(404, "故障报修不存在");
        }
        return convertToVO(faultReport);
    }

    @Override
    public FaultReport acceptFaultReport(Long id, Long handlerId) {
        FaultReport faultReport = this.getById(id);
        if (faultReport == null) {
            throw new BusinessException(404, "故障报修不存在");
        }

        if (!FaultReportStatus.PENDING.getCode().equals(faultReport.getStatus())) {
            throw new BusinessException(400, "只能接单待处理的故障");
        }

        faultReport.setStatus(FaultReportStatus.PROCESSING.getCode());
        faultReport.setHandlerId(handlerId);
        faultReport.setHandleTime(LocalDateTime.now());

        this.updateById(faultReport);
        
        Device device = deviceService.getById(faultReport.getDeviceId());
        if (device != null) {
            device.setStatus("MAINTENANCE");
            deviceService.updateDeviceStatus(device.getId(), device.getStatus());
        }
        
        return faultReport;
    }

    @Override
    public FaultReport handleFaultReport(Long id, String handleRemark) {
        FaultReport faultReport = this.getById(id);
        if (faultReport == null) {
            throw new BusinessException(404, "故障报修不存在");
        }

        if (!FaultReportStatus.PROCESSING.getCode().equals(faultReport.getStatus())) {
            throw new BusinessException(400, "只能处理处理中的故障");
        }

        faultReport.setStatus(FaultReportStatus.COMPLETED.getCode());
        faultReport.setHandleRemark(handleRemark);
        faultReport.setCompleteTime(LocalDateTime.now());

        this.updateById(faultReport);
        
        Device device = deviceService.getById(faultReport.getDeviceId());
        if (device != null) {
            device.setStatus("AVAILABLE");
            deviceService.updateDeviceStatus(device.getId(), device.getStatus());
        }

        return faultReport;
    }

    @Override
    public boolean deleteFaultReport(Long id) {
        return this.removeById(id);
    }

    private FaultReportVO convertToVO(FaultReport faultReport) {
        FaultReportVO vo = new FaultReportVO();
        BeanUtils.copyProperties(faultReport, vo);

        FaultReportStatus status = FaultReportStatus.fromCode(faultReport.getStatus());
        if (status != null) {
            vo.setStatusDesc(status.getDesc());
        }

        Device device = deviceService.getById(faultReport.getDeviceId());
        if (device != null) {
            vo.setDeviceName(device.getName());
        }

        return vo;
    }
}

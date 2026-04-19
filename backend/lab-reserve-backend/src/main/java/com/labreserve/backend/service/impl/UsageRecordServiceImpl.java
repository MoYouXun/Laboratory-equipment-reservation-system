package com.labreserve.backend.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.labreserve.backend.common.enums.UsageRecordStatus;
import com.labreserve.backend.common.exception.BusinessException;
import com.labreserve.backend.common.utils.UserContext;
import com.labreserve.backend.dto.UsageRecordDTO;
import com.labreserve.backend.dto.UsageRecordQueryDTO;
import com.labreserve.backend.entity.Device;
import com.labreserve.backend.entity.Reservation;
import com.labreserve.backend.entity.UsageRecord;
import com.labreserve.backend.mapper.UsageRecordMapper;
import com.labreserve.backend.service.DeviceService;
import com.labreserve.backend.service.ReservationService;
import com.labreserve.backend.service.UsageRecordService;
import com.labreserve.backend.vo.UsageRecordVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;

@Service
public class UsageRecordServiceImpl extends ServiceImpl<UsageRecordMapper, UsageRecord> implements UsageRecordService {

    @Autowired
    private DeviceService deviceService;

    @Autowired
    @Lazy
    private ReservationService reservationService;

    @Override
    public UsageRecord createUsageRecord(UsageRecordDTO usageRecordDTO) {
        Reservation reservation = reservationService.getById(usageRecordDTO.getReservationId());
        if (reservation == null) {
            throw new BusinessException(404, "预约不存在");
        }

        if (!"APPROVED".equals(reservation.getStatus())) {
            throw new BusinessException(400, "只能为已通过的预约创建使用记录");
        }

        Device device = deviceService.getById(reservation.getDeviceId());
        if (device == null) {
            throw new BusinessException(404, "设备不存在");
        }

        UsageRecord usageRecord = new UsageRecord();
        BeanUtils.copyProperties(usageRecordDTO, usageRecord);
        usageRecord.setDeviceId(reservation.getDeviceId());
        usageRecord.setUserId(reservation.getUserId());
        usageRecord.setStatus(UsageRecordStatus.IN_PROGRESS.getCode());
        if (usageRecord.getStartTime() == null) {
            usageRecord.setStartTime(LocalDateTime.now());
        }

        this.save(usageRecord);
        return usageRecord;
    }

    @Override
    public IPage<UsageRecordVO> getUsageRecordList(UsageRecordQueryDTO queryDTO) {
        Page<UsageRecord> page = new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize());

        LambdaQueryWrapper<UsageRecord> wrapper = new LambdaQueryWrapper<>();
        
        if (!UserContext.isAdmin() && queryDTO.getUserId() == null) {
            Long currentUserId = UserContext.getCurrentUserId();
            if (currentUserId != null) {
                wrapper.eq(UsageRecord::getUserId, currentUserId);
            }
        } else {
            wrapper.eq(queryDTO.getUserId() != null, UsageRecord::getUserId, queryDTO.getUserId());
        }
        
        wrapper.eq(queryDTO.getReservationId() != null, UsageRecord::getReservationId, queryDTO.getReservationId())
               .eq(queryDTO.getDeviceId() != null, UsageRecord::getDeviceId, queryDTO.getDeviceId())
               .eq(queryDTO.getStatus() != null && !queryDTO.getStatus().isEmpty(), UsageRecord::getStatus, queryDTO.getStatus())
               .ge(queryDTO.getStartTime() != null, UsageRecord::getStartTime, queryDTO.getStartTime())
               .le(queryDTO.getEndTime() != null, UsageRecord::getEndTime, queryDTO.getEndTime())
               .orderByDesc(UsageRecord::getCreateTime);

        IPage<UsageRecord> recordPage = this.page(page, wrapper);

        Page<UsageRecordVO> voPage = new Page<>(recordPage.getCurrent(), recordPage.getSize(), recordPage.getTotal());
        voPage.setRecords(recordPage.getRecords().stream().map(this::convertToVO).toList());

        return voPage;
    }

    @Override
    public UsageRecordVO getUsageRecordById(Long id) {
        UsageRecord usageRecord = this.getById(id);
        if (usageRecord == null) {
            throw new BusinessException(404, "使用记录不存在");
        }
        return convertToVO(usageRecord);
    }

    @Override
    public UsageRecord completeUsageRecord(Long id) {
        UsageRecord usageRecord = this.getById(id);
        if (usageRecord == null) {
            throw new BusinessException(404, "使用记录不存在");
        }

        if (!UsageRecordStatus.IN_PROGRESS.getCode().equals(usageRecord.getStatus())) {
            throw new BusinessException(400, "只能结束进行中的使用记录");
        }

        LocalDateTime endTime = LocalDateTime.now();
        usageRecord.setEndTime(endTime);
        
        Duration duration = Duration.between(usageRecord.getStartTime(), endTime);
        long minutes = duration.toMinutes();
        usageRecord.setDuration((int) minutes);
        
        usageRecord.setStatus(UsageRecordStatus.COMPLETED.getCode());

        this.updateById(usageRecord);
        return usageRecord;
    }

    @Override
    public boolean deleteUsageRecord(Long id) {
        return this.removeById(id);
    }

    @Override
    public boolean save(UsageRecord usageRecord) {
        return super.save(usageRecord);
    }

    private UsageRecordVO convertToVO(UsageRecord usageRecord) {
        UsageRecordVO vo = new UsageRecordVO();
        BeanUtils.copyProperties(usageRecord, vo);

        UsageRecordStatus status = UsageRecordStatus.fromCode(usageRecord.getStatus());
        if (status != null) {
            vo.setStatusDesc(status.getDesc());
        }

        Device device = deviceService.getById(usageRecord.getDeviceId());
        if (device != null) {
            vo.setDeviceName(device.getName());
        }

        return vo;
    }
}

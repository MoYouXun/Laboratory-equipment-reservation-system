package com.labreserve.backend.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.labreserve.backend.common.enums.DeviceStatus;
import com.labreserve.backend.common.enums.ReservationStatus;
import com.labreserve.backend.common.exception.BusinessException;
import com.labreserve.backend.common.utils.UserContext;
import com.labreserve.backend.dto.ReservationDTO;
import com.labreserve.backend.dto.ReservationQueryDTO;
import com.labreserve.backend.entity.Device;
import com.labreserve.backend.entity.Reservation;
import com.labreserve.backend.entity.UsageRecord;
import com.labreserve.backend.entity.User;
import com.labreserve.backend.mapper.ReservationMapper;
import com.labreserve.backend.service.DeviceService;
import com.labreserve.backend.service.ReservationService;
import com.labreserve.backend.service.UsageRecordService;
import com.labreserve.backend.service.UserService;
import com.labreserve.backend.vo.ReservationVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ReservationServiceImpl extends ServiceImpl<ReservationMapper, Reservation> implements ReservationService {

    @Autowired
    private DeviceService deviceService;

    @Autowired
    @Lazy
    private UsageRecordService usageRecordService;

    @Autowired
    private UserService userService;

    @Override
    public Reservation createReservation(ReservationDTO reservationDTO) {
        // 检查设备是否存在
        Device device = deviceService.getById(reservationDTO.getDeviceId());
        if (device == null) {
            throw new BusinessException(404, "设备不存在");
        }

        // 检查时间是否合法
        if (reservationDTO.getStartTime().isAfter(reservationDTO.getEndTime())) {
            throw new BusinessException(400, "开始时间不能晚于结束时间");
        }

        if (reservationDTO.getStartTime().isBefore(LocalDateTime.now())) {
            throw new BusinessException(400, "开始时间不能早于当前时间");
        }

        Reservation reservation = new Reservation();
        BeanUtils.copyProperties(reservationDTO, reservation);
        reservation.setStatus(ReservationStatus.PENDING.getCode());
        
        Long currentUserId = UserContext.getCurrentUserId();
        if (currentUserId == null) {
            throw new BusinessException(401, "未登录或登录已过期");
        }
        reservation.setUserId(currentUserId);

        this.save(reservation);
        return reservation;
    }

    @Override
    public IPage<ReservationVO> getReservationList(ReservationQueryDTO queryDTO) {
        Page<Reservation> page = new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize());

        LambdaQueryWrapper<Reservation> wrapper = new LambdaQueryWrapper<>();
        
        if (!UserContext.isAdmin() && queryDTO.getUserId() == null) {
            Long currentUserId = UserContext.getCurrentUserId();
            if (currentUserId != null) {
                wrapper.eq(Reservation::getUserId, currentUserId);
            }
        } else {
            wrapper.eq(queryDTO.getUserId() != null, Reservation::getUserId, queryDTO.getUserId());
        }
        
        wrapper.eq(queryDTO.getDeviceId() != null, Reservation::getDeviceId, queryDTO.getDeviceId())
               .eq(queryDTO.getStatus() != null && !queryDTO.getStatus().isEmpty(), Reservation::getStatus, queryDTO.getStatus())
               .ge(queryDTO.getStartTime() != null, Reservation::getStartTime, queryDTO.getStartTime())
               .le(queryDTO.getEndTime() != null, Reservation::getEndTime, queryDTO.getEndTime())
               .orderByDesc(Reservation::getCreateTime);

        IPage<Reservation> reservationPage = this.page(page, wrapper);

        Page<ReservationVO> voPage = new Page<>(reservationPage.getCurrent(), reservationPage.getSize(), reservationPage.getTotal());
        voPage.setRecords(reservationPage.getRecords().stream().map(this::convertToVO).toList());

        return voPage;
    }

    @Override
    public ReservationVO getReservationById(Long id) {
        Reservation reservation = super.getById(id);
        if (reservation == null) {
            throw new BusinessException(404, "预约不存在");
        }
        return convertToVO(reservation);
    }

    @Override
    public Reservation getById(Long id) {
        return super.getById(id);
    }

    @Override
    public Reservation approveReservation(Long id, boolean approved, String remark) {
        Reservation reservation = super.getById(id);
        if (reservation == null) {
            throw new BusinessException(404, "预约不存在");
        }

        if (!ReservationStatus.PENDING.getCode().equals(reservation.getStatus())) {
            throw new BusinessException(400, "只能审核待审核状态的预约");
        }

        if (approved) {
            // 审核通过时检查时间冲突
            LocalDateTime startTime = reservation.getStartTime();
            LocalDateTime endTime = reservation.getEndTime();
            int count = baseMapper.checkTimeConflict(reservation.getDeviceId(), startTime, endTime);
            if (count > 0) {
                throw new BusinessException(400, "该时间段已被预约");
            }
            
            reservation.setStatus(ReservationStatus.APPROVED.getCode());
        } else {
            reservation.setStatus(ReservationStatus.REJECTED.getCode());
        }
        reservation.setRemark(remark);

        this.updateById(reservation);
        return reservation;
    }

    @Override
    public boolean cancelReservation(Long id) {
        Reservation reservation = super.getById(id);
        if (reservation == null) {
            throw new BusinessException(404, "预约不存在");
        }

        if (!ReservationStatus.PENDING.getCode().equals(reservation.getStatus()) &&
            !ReservationStatus.APPROVED.getCode().equals(reservation.getStatus())) {
            throw new BusinessException(400, "只能取消待审核或已通过的预约");
        }

        reservation.setStatus(ReservationStatus.CANCELLED.getCode());
        
        return this.updateById(reservation);
    }

    @Override
    public boolean completeReservation(Long id) {
        Reservation reservation = super.getById(id);
        if (reservation == null) {
            throw new BusinessException(404, "预约不存在");
        }

        if (!ReservationStatus.APPROVED.getCode().equals(reservation.getStatus())) {
            throw new BusinessException(400, "只能完成已通过的预约");
        }

        reservation.setStatus(ReservationStatus.COMPLETED.getCode());
        
        this.updateById(reservation);

        UsageRecord usageRecord = new UsageRecord();
        usageRecord.setReservationId(reservation.getId());
        usageRecord.setDeviceId(reservation.getDeviceId());
        usageRecord.setUserId(reservation.getUserId());
        usageRecord.setStartTime(reservation.getStartTime());
        usageRecord.setEndTime(reservation.getEndTime());
        usageRecord.setStatus("COMPLETED");
        usageRecord.setPurpose(reservation.getPurpose());
        usageRecord.setRemark(reservation.getRemark());
        
        LocalDateTime startTime = reservation.getStartTime();
        LocalDateTime endTime = reservation.getEndTime();
        if (startTime != null && endTime != null) {
            long minutes = java.time.Duration.between(startTime, endTime).toMinutes();
            usageRecord.setDuration((int) minutes);
        }
        
        System.out.println("=== 创建使用记录 ===");
        System.out.println("预约ID: " + reservation.getId());
        System.out.println("用户ID: " + reservation.getUserId());
        System.out.println("设备ID: " + reservation.getDeviceId());
        System.out.println("开始时间: " + reservation.getStartTime());
        System.out.println("结束时间: " + reservation.getEndTime());
        System.out.println("用途: " + reservation.getPurpose());
        System.out.println("备注: " + reservation.getRemark());
        
        usageRecordService.save(usageRecord);
        
        System.out.println("使用记录创建成功，ID: " + usageRecord.getId());
        System.out.println("=== 创建使用记录结束 ===");
        
        return true;
    }

    @Override
    public boolean deleteReservation(Long id) {
        return this.removeById(id);
    }

    @Override
    public boolean checkTimeConflict(Long deviceId, ReservationDTO reservationDTO) {
        int count = baseMapper.checkTimeConflict(deviceId, reservationDTO.getStartTime(), reservationDTO.getEndTime());
        return count > 0;
    }

    @Override
    public void cleanExpiredReservations() {
        // 查询已过期的待审核预约
        var expiredReservations = baseMapper.selectExpiredReservations(LocalDateTime.now());
        for (Reservation reservation : expiredReservations) {
            reservation.setStatus(ReservationStatus.CANCELLED.getCode());
            reservation.setRemark("系统自动取消：预约时间已过期");
            this.updateById(reservation);
        }
    }

    @Override
    public void autoCompleteExpiredReservations() {
        String currentTime = LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("[" + currentTime + "] 开始自动完成过期预约");
        
        var expiredReservations = baseMapper.selectExpiredApprovedReservations(LocalDateTime.now());
        System.out.println("找到 " + expiredReservations.size() + " 个过期预约");
        
        for (Reservation reservation : expiredReservations) {
            try {
                completeReservation(reservation.getId());
                System.out.println("自动完成过期预约，ID: " + reservation.getId());
            } catch (Exception e) {
                System.err.println("自动完成预约失败，ID: " + reservation.getId() + ", 错误: " + e.getMessage());
            }
        }
        
        System.out.println("[" + currentTime + "] 自动完成过期预约完成");
    }

    @Override
    public List<ReservationVO> getConflictReservations(Long deviceId, LocalDateTime startTime, LocalDateTime endTime) {
        List<Reservation> conflicts = baseMapper.selectConflictReservations(deviceId, startTime, endTime);
        return conflicts.stream().map(this::convertToVO).toList();
    }

    @Override
    public void batchApprove(List<Long> approveIds, List<Long> rejectIds) {
        if (rejectIds != null && !rejectIds.isEmpty()) {
            for (Long id : rejectIds) {
                approveReservation(id, false, null);
            }
        }
        
        if (approveIds != null && !approveIds.isEmpty()) {
            List<Reservation> reservations = this.listByIds(approveIds);
            
            reservations.sort((a, b) -> a.getCreateTime().compareTo(b.getCreateTime()));
            
            for (Reservation reservation : reservations) {
                try {
                    approveReservation(reservation.getId(), true, null);
                } catch (BusinessException e) {
                    if (e.getMessage().contains("该时间段已被预约")) {
                        approveReservation(reservation.getId(), false, "自动拒绝：与其他预约时间冲突");
                    } else {
                        throw e;
                    }
                }
            }
        }
    }

    private ReservationVO convertToVO(Reservation reservation) {
        ReservationVO vo = new ReservationVO();
        BeanUtils.copyProperties(reservation, vo);

        ReservationStatus status = ReservationStatus.fromCode(reservation.getStatus());
        if (status != null) {
            vo.setStatusDesc(status.getDesc());
        }

        // 查询设备名称
        Device device = deviceService.getById(reservation.getDeviceId());
        if (device != null) {
            vo.setDeviceName(device.getName());
        }

        // 查询用户名称
        User user = userService.getUserById(reservation.getUserId());
        if (user != null) {
            vo.setUserName(user.getRealName());
        }

        return vo;
    }
}

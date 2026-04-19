package com.labreserve.backend.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.labreserve.backend.dto.StatisticsQueryDTO;
import com.labreserve.backend.entity.Device;
import com.labreserve.backend.entity.Reservation;
import com.labreserve.backend.entity.UsageRecord;
import com.labreserve.backend.mapper.ReservationMapper;
import com.labreserve.backend.mapper.UsageRecordMapper;
import com.labreserve.backend.service.DeviceService;
import com.labreserve.backend.service.StatisticsService;
import com.labreserve.backend.service.UserService;
import com.labreserve.backend.vo.DeviceStatusStatisticsVO;
import com.labreserve.backend.vo.DeviceUsageStatisticsVO;
import com.labreserve.backend.vo.ReservationStatisticsVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class StatisticsServiceImpl extends ServiceImpl<ReservationMapper, Reservation> implements StatisticsService {

    @Autowired
    private DeviceService deviceService;

    @Autowired
    private UsageRecordMapper usageRecordMapper;

    @Autowired
    private UserService userService;

    @Autowired
    private ReservationMapper reservationMapper;

    @Override
    public List<DeviceUsageStatisticsVO> getDeviceUsageStatistics(StatisticsQueryDTO queryDTO) {
        LambdaQueryWrapper<UsageRecord> wrapper = new LambdaQueryWrapper<>();
        
        if (queryDTO.getStartDate() != null) {
            wrapper.ge(UsageRecord::getStartTime, queryDTO.getStartDate().atStartOfDay());
        }
        if (queryDTO.getEndDate() != null) {
            wrapper.le(UsageRecord::getStartTime, queryDTO.getEndDate().atTime(23, 59, 59));
        }
        if (queryDTO.getDeviceId() != null) {
            wrapper.eq(UsageRecord::getDeviceId, queryDTO.getDeviceId());
        }

        List<UsageRecord> usageRecords = usageRecordMapper.selectList(wrapper);

        Map<Long, List<UsageRecord>> groupedByDevice = usageRecords.stream()
                .collect(Collectors.groupingBy(UsageRecord::getDeviceId));

        List<DeviceUsageStatisticsVO> result = new ArrayList<>();

        LambdaQueryWrapper<Device> deviceWrapper = new LambdaQueryWrapper<>();
        if (queryDTO.getDeviceId() != null) {
            deviceWrapper.eq(Device::getId, queryDTO.getDeviceId());
        }
        List<Device> allDevices = deviceService.list(deviceWrapper);

        for (Device device : allDevices) {
            Long deviceId = device.getId();
            List<UsageRecord> records = groupedByDevice.getOrDefault(deviceId, new ArrayList<>());

            DeviceUsageStatisticsVO vo = new DeviceUsageStatisticsVO();
            vo.setDeviceId(deviceId);
            vo.setDeviceName(device.getName());
            vo.setCategory(device.getCategory());
            vo.setUsageCount((long) records.size());

            int totalDuration = records.stream()
                    .filter(r -> r.getDuration() != null)
                    .mapToInt(UsageRecord::getDuration)
                    .sum();
            vo.setTotalDuration(totalDuration);

            double utilizationRate = calculateUtilizationRate(totalDuration, queryDTO);
            vo.setUtilizationRate(utilizationRate);

            result.add(vo);
        }

        return result;
    }

    @Override
    public List<ReservationStatisticsVO> getReservationStatisticsByDate(StatisticsQueryDTO queryDTO) {
        LambdaQueryWrapper<Reservation> wrapper = new LambdaQueryWrapper<>();
        
        if (queryDTO.getStartDate() != null) {
            wrapper.ge(Reservation::getStartTime, queryDTO.getStartDate().atStartOfDay());
        }
        if (queryDTO.getEndDate() != null) {
            wrapper.le(Reservation::getStartTime, queryDTO.getEndDate().atTime(23, 59, 59));
        }
        if (queryDTO.getDeviceId() != null) {
            wrapper.eq(Reservation::getDeviceId, queryDTO.getDeviceId());
        }

        wrapper.orderByAsc(Reservation::getStartTime);

        List<Reservation> reservations = this.list(wrapper);

        Map<String, List<Reservation>> groupedByDate = reservations.stream()
                .collect(Collectors.groupingBy(r -> 
                        r.getStartTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"))));

        List<ReservationStatisticsVO> result = new ArrayList<>();

        for (Map.Entry<String, List<Reservation>> entry : groupedByDate.entrySet()) {
            String date = entry.getKey();
            List<Reservation> records = entry.getValue();

            ReservationStatisticsVO vo = new ReservationStatisticsVO();
            vo.setDate(date);
            vo.setReservationCount((long) records.size());
            vo.setApprovedCount(records.stream().filter(r -> "APPROVED".equals(r.getStatus())).count());
            vo.setPendingCount(records.stream().filter(r -> "PENDING".equals(r.getStatus())).count());
            vo.setCompletedCount(records.stream().filter(r -> "COMPLETED".equals(r.getStatus())).count());

            result.add(vo);
        }

        result.sort((a, b) -> a.getDate().compareTo(b.getDate()));

        return result;
    }

    @Override
    public List<ReservationStatisticsVO> getReservationStatisticsByDevice(StatisticsQueryDTO queryDTO) {
        LambdaQueryWrapper<Reservation> wrapper = new LambdaQueryWrapper<>();
        
        if (queryDTO.getStartDate() != null) {
            wrapper.ge(Reservation::getStartTime, queryDTO.getStartDate().atStartOfDay());
        }
        if (queryDTO.getEndDate() != null) {
            wrapper.le(Reservation::getStartTime, queryDTO.getEndDate().atTime(23, 59, 59));
        }

        List<Reservation> reservations = this.list(wrapper);

        Map<Long, List<Reservation>> groupedByDevice = reservations.stream()
                .collect(Collectors.groupingBy(Reservation::getDeviceId));

        List<ReservationStatisticsVO> result = new ArrayList<>();

        for (Map.Entry<Long, List<Reservation>> entry : groupedByDevice.entrySet()) {
            Long deviceId = entry.getKey();
            List<Reservation> records = entry.getValue();

            Device device = deviceService.getById(deviceId);
            if (device == null) {
                continue;
            }

            ReservationStatisticsVO vo = new ReservationStatisticsVO();
            vo.setDate(device.getName());
            vo.setReservationCount((long) records.size());
            vo.setApprovedCount(records.stream().filter(r -> "APPROVED".equals(r.getStatus())).count());
            vo.setPendingCount(records.stream().filter(r -> "PENDING".equals(r.getStatus())).count());
            vo.setCompletedCount(records.stream().filter(r -> "COMPLETED".equals(r.getStatus())).count());

            result.add(vo);
        }

        return result;
    }

    private double calculateUtilizationRate(int totalDuration, StatisticsQueryDTO queryDTO) {
        LocalDate startDate = queryDTO.getStartDate();
        LocalDate endDate = queryDTO.getEndDate();
        
        if (startDate == null || endDate == null) {
            return 0.0;
        }

        int days = (int) java.time.temporal.ChronoUnit.DAYS.between(startDate, endDate) + 1;
        int totalAvailableMinutes = days * 8 * 60;

        if (totalAvailableMinutes == 0) {
            return 0.0;
        }

        BigDecimal rate = new BigDecimal(totalDuration)
                .divide(new BigDecimal(totalAvailableMinutes), 4, RoundingMode.HALF_UP)
                .multiply(new BigDecimal(100));

        double result = rate.doubleValue();
        
        return Math.min(result, 100.0);
    }

    @Override
    public Long getTotalUsers() {
        return userService.count();
    }

    @Override
    public DeviceStatusStatisticsVO getDeviceStatusStatistics() {
        DeviceStatusStatisticsVO vo = new DeviceStatusStatisticsVO();
        
        LambdaQueryWrapper<Device> wrapper = new LambdaQueryWrapper<>();
        List<Device> allDevices = deviceService.list(wrapper);
        
        LocalDateTime now = LocalDateTime.now();
        
        long availableCount = 0;
        long inUseCount = 0;
        long maintenanceCount = 0;
        
        for (Device device : allDevices) {
            String baseStatus = device.getStatus();
            
            if ("MAINTENANCE".equals(baseStatus) || "UNAVAILABLE".equals(baseStatus)) {
                if ("MAINTENANCE".equals(baseStatus)) {
                    maintenanceCount++;
                }
                continue;
            }
            
            int currentReservations = reservationMapper.countCurrentReservations(device.getId(), now);
            
            if (currentReservations > 0) {
                inUseCount++;
            } else {
                availableCount++;
            }
        }
        
        vo.setTotalDevices((long) allDevices.size());
        vo.setAvailableDevices(availableCount);
        vo.setInUseDevices(inUseCount);
        vo.setMaintenanceDevices(maintenanceCount);
        
        return vo;
    }

    @Override
    public List<Reservation> getReservationTimeDistribution(StatisticsQueryDTO queryDTO) {
        LambdaQueryWrapper<Reservation> wrapper = new LambdaQueryWrapper<>();
        
        if (queryDTO.getStartDate() != null) {
            wrapper.ge(Reservation::getStartTime, queryDTO.getStartDate().atStartOfDay());
        }
        if (queryDTO.getEndDate() != null) {
            wrapper.le(Reservation::getStartTime, queryDTO.getEndDate().atTime(23, 59, 59));
        }
        if (queryDTO.getDeviceId() != null) {
            wrapper.eq(Reservation::getDeviceId, queryDTO.getDeviceId());
        }

        wrapper.orderByAsc(Reservation::getStartTime);

        return this.list(wrapper);
    }
}

package com.labreserve.backend.service;

import com.labreserve.backend.dto.StatisticsQueryDTO;
import com.labreserve.backend.entity.Reservation;
import com.labreserve.backend.vo.DeviceStatusStatisticsVO;
import com.labreserve.backend.vo.DeviceUsageStatisticsVO;
import com.labreserve.backend.vo.ReservationStatisticsVO;

import java.util.List;

public interface StatisticsService {

    /**
     * 设备利用率统计
     */
    List<DeviceUsageStatisticsVO> getDeviceUsageStatistics(StatisticsQueryDTO queryDTO);

    /**
     * 预约统计（按日期）
     */
    List<ReservationStatisticsVO> getReservationStatisticsByDate(StatisticsQueryDTO queryDTO);

    /**
     * 预约统计（按设备）
     */
    List<ReservationStatisticsVO> getReservationStatisticsByDevice(StatisticsQueryDTO queryDTO);

    /**
     * 获取用户总数
     */
    Long getTotalUsers();

    /**
     * 获取设备状态统计
     */
    DeviceStatusStatisticsVO getDeviceStatusStatistics();

    /**
     * 获取预约时间分布
     */
    List<Reservation> getReservationTimeDistribution(StatisticsQueryDTO queryDTO);
}

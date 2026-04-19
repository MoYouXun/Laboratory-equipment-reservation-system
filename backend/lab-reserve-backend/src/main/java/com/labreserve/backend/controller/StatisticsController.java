package com.labreserve.backend.controller;

import com.labreserve.backend.common.annotation.RequireRole;
import com.labreserve.backend.common.result.Result;
import com.labreserve.backend.dto.StatisticsQueryDTO;
import com.labreserve.backend.entity.Reservation;
import com.labreserve.backend.service.StatisticsService;
import com.labreserve.backend.vo.DeviceStatusStatisticsVO;
import com.labreserve.backend.vo.DeviceUsageStatisticsVO;
import com.labreserve.backend.vo.ReservationStatisticsVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/statistics")
public class StatisticsController {

    @Autowired
    private StatisticsService statisticsService;

    @GetMapping("/device-usage")
    @RequireRole("ADMIN")
    public Result<List<DeviceUsageStatisticsVO>> getDeviceUsageStatistics(StatisticsQueryDTO queryDTO) {
        List<DeviceUsageStatisticsVO> list = statisticsService.getDeviceUsageStatistics(queryDTO);
        return Result.success(list);
    }

    @GetMapping("/reservation-by-date")
    @RequireRole("ADMIN")
    public Result<List<ReservationStatisticsVO>> getReservationStatisticsByDate(StatisticsQueryDTO queryDTO) {
        List<ReservationStatisticsVO> list = statisticsService.getReservationStatisticsByDate(queryDTO);
        return Result.success(list);
    }

    @GetMapping("/reservation-by-device")
    @RequireRole("ADMIN")
    public Result<List<ReservationStatisticsVO>> getReservationStatisticsByDevice(StatisticsQueryDTO queryDTO) {
        List<ReservationStatisticsVO> list = statisticsService.getReservationStatisticsByDevice(queryDTO);
        return Result.success(list);
    }

    @GetMapping("/total-users")
    @RequireRole("ADMIN")
    public Result<Long> getTotalUsers() {
        Long totalUsers = statisticsService.getTotalUsers();
        return Result.success(totalUsers);
    }

    @GetMapping("/device-status")
    @RequireRole("ADMIN")
    public Result<DeviceStatusStatisticsVO> getDeviceStatusStatistics() {
        DeviceStatusStatisticsVO deviceStatus = statisticsService.getDeviceStatusStatistics();
        return Result.success(deviceStatus);
    }

    @GetMapping("/time-distribution")
    @RequireRole("ADMIN")
    public Result<List<Reservation>> getReservationTimeDistribution(StatisticsQueryDTO queryDTO) {
        List<Reservation> reservations = statisticsService.getReservationTimeDistribution(queryDTO);
        return Result.success(reservations);
    }
}

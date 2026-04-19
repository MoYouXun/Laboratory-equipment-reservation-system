package com.labreserve.backend.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.labreserve.backend.common.annotation.RequireRole;
import com.labreserve.backend.common.enums.ReservationStatus;
import com.labreserve.backend.common.result.Result;
import com.labreserve.backend.dto.ReservationDTO;
import com.labreserve.backend.dto.ReservationQueryDTO;
import com.labreserve.backend.entity.Reservation;
import com.labreserve.backend.service.ReservationService;
import com.labreserve.backend.vo.ReservationVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/reservation")
public class ReservationController {

    @Autowired
    private ReservationService reservationService;

    @GetMapping("/list")
    @RequireRole({"ADMIN", "USER"})
    public Result<IPage<ReservationVO>> getReservationList(ReservationQueryDTO queryDTO) {
        IPage<ReservationVO> page = reservationService.getReservationList(queryDTO);
        return Result.success(page);
    }

    @GetMapping("/{id}")
    @RequireRole({"ADMIN", "USER"})
    public Result<ReservationVO> getReservationById(@PathVariable Long id) {
        ReservationVO reservationVO = reservationService.getReservationById(id);
        return Result.success(reservationVO);
    }

    @PostMapping
    @RequireRole({"ADMIN", "USER"})
    public Result<Reservation> createReservation(@RequestBody ReservationDTO reservationDTO) {
        Reservation reservation = reservationService.createReservation(reservationDTO);
        return Result.success("预约创建成功", reservation);
    }

    @PutMapping("/{id}/approve")
    @RequireRole("ADMIN")
    public Result<Reservation> approveReservation(@PathVariable Long id, 
                                                   @RequestParam boolean approved,
                                                   @RequestParam(required = false) String remark) {
        Reservation reservation = reservationService.approveReservation(id, approved, remark);
        return Result.success("审核完成", reservation);
    }

    @PutMapping("/{id}/cancel")
    @RequireRole({"ADMIN", "USER"})
    public Result<Void> cancelReservation(@PathVariable Long id) {
        reservationService.cancelReservation(id);
        return Result.success();
    }

    @PutMapping("/{id}/complete")
    @RequireRole({"ADMIN", "USER"})
    public Result<Void> completeReservation(@PathVariable Long id) {
        reservationService.completeReservation(id);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @RequireRole("ADMIN")
    public Result<Void> deleteReservation(@PathVariable Long id) {
        reservationService.deleteReservation(id);
        return Result.success();
    }

    @GetMapping("/status/list")
    public Result<ReservationStatus[]> getStatusList() {
        return Result.success(ReservationStatus.values());
    }

    @PostMapping("/check-conflict")
    public Result<Boolean> checkTimeConflict(@RequestBody ReservationDTO reservationDTO) {
        boolean hasConflict = reservationService.checkTimeConflict(reservationDTO.getDeviceId(), reservationDTO);
        return Result.success(hasConflict);
    }

    @PostMapping("/auto-complete-expired")
    @RequireRole("ADMIN")
    public Result<String> autoCompleteExpiredReservations() {
        try {
            reservationService.autoCompleteExpiredReservations();
            return Result.success("自动完成过期预约成功");
        } catch (Exception e) {
            return Result.error(500, "自动完成过期预约失败：" + e.getMessage());
        }
    }

    @GetMapping("/conflict")
    @RequireRole("ADMIN")
    public Result<java.util.List<ReservationVO>> getConflictReservations(@RequestParam Long deviceId,
                                                                            @RequestParam String startTime,
                                                                            @RequestParam String endTime) {
        java.time.LocalDateTime start = java.time.LocalDateTime.parse(startTime);
        java.time.LocalDateTime end = java.time.LocalDateTime.parse(endTime);
        java.util.List<ReservationVO> conflicts = reservationService.getConflictReservations(deviceId, start, end);
        return Result.success(conflicts);
    }

    @PostMapping("/batch-approve")
    @RequireRole("ADMIN")
    public Result<String> batchApprove(@RequestBody java.util.Map<String, java.util.List<Long>> request) {
        java.util.List<Long> approveIds = request.get("approveIds");
        java.util.List<Long> rejectIds = request.get("rejectIds");
        reservationService.batchApprove(approveIds, rejectIds);
        return Result.success("批量审核完成");
    }
}

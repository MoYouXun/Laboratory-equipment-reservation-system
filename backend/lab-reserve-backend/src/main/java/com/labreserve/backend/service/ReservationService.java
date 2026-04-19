package com.labreserve.backend.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.labreserve.backend.dto.ReservationDTO;
import com.labreserve.backend.dto.ReservationQueryDTO;
import com.labreserve.backend.entity.Reservation;
import com.labreserve.backend.vo.ReservationVO;

import java.time.LocalDateTime;
import java.util.List;

public interface ReservationService {

    /**
     * 创建预约
     */
    Reservation createReservation(ReservationDTO reservationDTO);

    /**
     * 查询预约列表
     */
    IPage<ReservationVO> getReservationList(ReservationQueryDTO queryDTO);

    /**
     * 查询预约详情
     */
    ReservationVO getReservationById(Long id);

    /**
     * 根据ID获取预约
     */
    Reservation getById(Long id);

    /**
     * 审核预约
     */
    Reservation approveReservation(Long id, boolean approved, String remark);

    /**
     * 取消预约
     */
    boolean cancelReservation(Long id);

    /**
     * 完成预约
     */
    boolean completeReservation(Long id);

    /**
     * 删除预约
     */
    boolean deleteReservation(Long id);

    /**
     * 检查时间段是否冲突
     */
    boolean checkTimeConflict(Long deviceId, ReservationDTO reservationDTO);

    /**
     * 清理过期预约
     */
    void cleanExpiredReservations();

    /**
     * 自动完成过期预约
     */
    void autoCompleteExpiredReservations();

    /**
     * 查询冲突的预约
     */
    List<ReservationVO> getConflictReservations(Long deviceId, LocalDateTime startTime, LocalDateTime endTime);

    /**
     * 批量审核预约
     */
    void batchApprove(List<Long> approveIds, List<Long> rejectIds);
}

package com.labreserve.backend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.labreserve.backend.entity.Reservation;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface ReservationMapper extends BaseMapper<Reservation> {

    /**
     * 检查时间段是否冲突（只检查已通过的预约）
     */
    @Select("SELECT COUNT(*) FROM reservation " +
            "WHERE device_id = #{deviceId} " +
            "AND status = 'APPROVED' " +
            "AND deleted = 0 " +
            "AND ((start_time <= #{endTime} AND end_time >= #{startTime}))")
    int checkTimeConflict(@Param("deviceId") Long deviceId,
                          @Param("startTime") LocalDateTime startTime,
                          @Param("endTime") LocalDateTime endTime);

    /**
     * 检查时间段是否冲突（排除指定预约ID）
     */
    @Select("SELECT COUNT(*) FROM reservation " +
            "WHERE device_id = #{deviceId} " +
            "AND id != #{excludeId} " +
            "AND status IN ('APPROVED', 'PENDING') " +
            "AND deleted = 0 " +
            "AND ((start_time <= #{endTime} AND end_time >= #{startTime}))")
    int checkTimeConflictExcludeId(@Param("deviceId") Long deviceId,
                                   @Param("startTime") LocalDateTime startTime,
                                   @Param("endTime") LocalDateTime endTime,
                                   @Param("excludeId") Long excludeId);

    /**
     * 查询过期预约
     */
    @Select("SELECT * FROM reservation " +
            "WHERE status = 'PENDING' " +
            "AND end_time < #{now} " +
            "AND deleted = 0")
    List<Reservation> selectExpiredReservations(@Param("now") LocalDateTime now);

    /**
     * 查询设备当前是否有正在进行的预约
     */
    @Select("SELECT COUNT(*) FROM reservation " +
            "WHERE device_id = #{deviceId} " +
            "AND status = 'APPROVED' " +
            "AND deleted = 0 " +
            "AND start_time <= #{now} " +
            "AND end_time >= #{now}")
    int countCurrentReservations(@Param("deviceId") Long deviceId, @Param("now") LocalDateTime now);

    /**
     * 查询已过期但未完成的预约
     */
    @Select("SELECT * FROM reservation " +
            "WHERE status = 'APPROVED' " +
            "AND end_time < #{now} " +
            "AND deleted = 0")
    List<Reservation> selectExpiredApprovedReservations(@Param("now") LocalDateTime now);

    /**
     * 查询特定设备已过期但未完成的预约
     */
    @Select("SELECT * FROM reservation " +
            "WHERE device_id = #{deviceId} " +
            "AND status = 'APPROVED' " +
            "AND end_time < #{now} " +
            "AND deleted = 0")
    List<Reservation> selectExpiredApprovedReservationsForDevice(@Param("deviceId") Long deviceId, @Param("now") LocalDateTime now);

    /**
     * 查询冲突的预约（待审核状态）
     */
    @Select("SELECT * FROM reservation " +
            "WHERE device_id = #{deviceId} " +
            "AND status = 'PENDING' " +
            "AND deleted = 0 " +
            "AND ((start_time <= #{endTime} AND end_time >= #{startTime}))")
    List<Reservation> selectConflictReservations(@Param("deviceId") Long deviceId,
                                                  @Param("startTime") LocalDateTime startTime,
                                                  @Param("endTime") LocalDateTime endTime);
}

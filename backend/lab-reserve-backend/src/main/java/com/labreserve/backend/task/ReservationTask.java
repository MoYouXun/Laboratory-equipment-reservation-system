package com.labreserve.backend.task;

import com.labreserve.backend.service.ReservationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Component
public class ReservationTask {

    @Autowired
    private ReservationService reservationService;

    @PostConstruct
    public void init() {
        String currentTime = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("[" + currentTime + "] ReservationTask 初始化成功，定时任务已加载");
    }

    @Scheduled(fixedRate = 60000)
    public void autoCleanExpiredReservations() {
        try {
            String currentTime = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            System.out.println("[" + currentTime + "] 执行自动清理过期预约任务");
            reservationService.cleanExpiredReservations();
        } catch (Exception e) {
            System.err.println("自动清理过期预约失败: " + e.getMessage());
        }
    }

    @Scheduled(fixedRate = 60000)
    public void autoCompleteExpiredReservations() {
        try {
            String currentTime = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            System.out.println("[" + currentTime + "] 执行自动完成过期预约任务");
            reservationService.autoCompleteExpiredReservations();
        } catch (Exception e) {
            System.err.println("自动完成过期预约失败: " + e.getMessage());
        }
    }
}
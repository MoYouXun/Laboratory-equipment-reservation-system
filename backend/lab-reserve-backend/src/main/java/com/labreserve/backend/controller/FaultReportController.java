package com.labreserve.backend.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.labreserve.backend.common.annotation.RequireRole;
import com.labreserve.backend.common.result.Result;
import com.labreserve.backend.dto.FaultReportDTO;
import com.labreserve.backend.dto.FaultReportQueryDTO;
import com.labreserve.backend.entity.FaultReport;
import com.labreserve.backend.service.FaultReportService;
import com.labreserve.backend.vo.FaultReportVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/fault-report")
public class FaultReportController {

    @Autowired
    private FaultReportService faultReportService;

    @GetMapping("/list")
    public Result<IPage<FaultReportVO>> getFaultReportList(FaultReportQueryDTO queryDTO) {
        IPage<FaultReportVO> page = faultReportService.getFaultReportList(queryDTO);
        return Result.success(page);
    }

    @GetMapping("/{id}")
    @RequireRole({"ADMIN", "MAINTAINER", "USER"})
    public Result<FaultReportVO> getFaultReportById(@PathVariable Long id) {
        FaultReportVO faultReportVO = faultReportService.getFaultReportById(id);
        return Result.success(faultReportVO);
    }

    @PostMapping
    @RequireRole({"ADMIN", "USER"})
    public Result<FaultReport> createFaultReport(@RequestBody FaultReportDTO faultReportDTO) {
        FaultReport faultReport = faultReportService.createFaultReport(faultReportDTO);
        return Result.success("故障报修创建成功", faultReport);
    }

    @PutMapping("/{id}/accept")
    @RequireRole({"ADMIN", "MAINTAINER"})
    public Result<FaultReport> acceptFaultReport(@PathVariable Long id, @RequestParam Long handlerId) {
        FaultReport faultReport = faultReportService.acceptFaultReport(id, handlerId);
        return Result.success("接单成功", faultReport);
    }

    @PutMapping("/{id}/handle")
    @RequireRole({"ADMIN", "MAINTAINER"})
    public Result<FaultReport> handleFaultReport(@PathVariable Long id, @RequestParam String handleRemark) {
        FaultReport faultReport = faultReportService.handleFaultReport(id, handleRemark);
        return Result.success("故障处理完成", faultReport);
    }

    @DeleteMapping("/{id}")
    @RequireRole("ADMIN")
    public Result<Void> deleteFaultReport(@PathVariable Long id) {
        faultReportService.deleteFaultReport(id);
        return Result.success();
    }
}

package com.labreserve.backend.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.labreserve.backend.common.annotation.RequireRole;
import com.labreserve.backend.common.result.Result;
import com.labreserve.backend.dto.UsageRecordDTO;
import com.labreserve.backend.dto.UsageRecordQueryDTO;
import com.labreserve.backend.entity.UsageRecord;
import com.labreserve.backend.service.UsageRecordService;
import com.labreserve.backend.vo.UsageRecordVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/usage-record")
public class UsageRecordController {

    @Autowired
    private UsageRecordService usageRecordService;

    @GetMapping("/list")
    @RequireRole({"ADMIN", "USER"})
    public Result<IPage<UsageRecordVO>> getUsageRecordList(UsageRecordQueryDTO queryDTO) {
        IPage<UsageRecordVO> page = usageRecordService.getUsageRecordList(queryDTO);
        return Result.success(page);
    }

    @GetMapping("/{id}")
    @RequireRole({"ADMIN", "USER"})
    public Result<UsageRecordVO> getUsageRecordById(@PathVariable Long id) {
        UsageRecordVO usageRecordVO = usageRecordService.getUsageRecordById(id);
        return Result.success(usageRecordVO);
    }

    @PostMapping
    @RequireRole({"ADMIN", "USER"})
    public Result<UsageRecord> createUsageRecord(@RequestBody UsageRecordDTO usageRecordDTO) {
        UsageRecord usageRecord = usageRecordService.createUsageRecord(usageRecordDTO);
        return Result.success("使用记录创建成功", usageRecord);
    }

    @PutMapping("/{id}/complete")
    @RequireRole({"ADMIN", "USER"})
    public Result<UsageRecord> completeUsageRecord(@PathVariable Long id) {
        UsageRecord usageRecord = usageRecordService.completeUsageRecord(id);
        return Result.success("使用记录已完成", usageRecord);
    }

    @DeleteMapping("/{id}")
    @RequireRole("ADMIN")
    public Result<Void> deleteUsageRecord(@PathVariable Long id) {
        usageRecordService.deleteUsageRecord(id);
        return Result.success();
    }
}

package com.labreserve.backend.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.labreserve.backend.dto.UsageRecordDTO;
import com.labreserve.backend.dto.UsageRecordQueryDTO;
import com.labreserve.backend.entity.UsageRecord;
import com.labreserve.backend.vo.UsageRecordVO;

public interface UsageRecordService {

    /**
     * 创建使用记录
     */
    UsageRecord createUsageRecord(UsageRecordDTO usageRecordDTO);

    /**
     * 查询使用记录列表
     */
    IPage<UsageRecordVO> getUsageRecordList(UsageRecordQueryDTO queryDTO);

    /**
     * 查询使用记录详情
     */
    UsageRecordVO getUsageRecordById(Long id);

    /**
     * 结束使用记录
     */
    UsageRecord completeUsageRecord(Long id);

    /**
     * 删除使用记录
     */
    boolean deleteUsageRecord(Long id);

    /**
     * 保存使用记录
     */
    boolean save(UsageRecord usageRecord);
}

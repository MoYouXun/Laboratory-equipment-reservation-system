package com.labreserve.backend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.labreserve.backend.entity.UsageRecord;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UsageRecordMapper extends BaseMapper<UsageRecord> {
}

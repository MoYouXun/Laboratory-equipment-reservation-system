package com.labreserve.backend.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.labreserve.backend.dto.FaultReportDTO;
import com.labreserve.backend.dto.FaultReportQueryDTO;
import com.labreserve.backend.entity.FaultReport;
import com.labreserve.backend.vo.FaultReportVO;

public interface FaultReportService {

    /**
     * 创建故障报修
     */
    FaultReport createFaultReport(FaultReportDTO faultReportDTO);

    /**
     * 查询故障列表
     */
    IPage<FaultReportVO> getFaultReportList(FaultReportQueryDTO queryDTO);

    /**
     * 查询故障详情
     */
    FaultReportVO getFaultReportById(Long id);

    /**
     * 接单
     */
    FaultReport acceptFaultReport(Long id, Long handlerId);

    /**
     * 处理故障
     */
    FaultReport handleFaultReport(Long id, String handleRemark);

    /**
     * 删除故障
     */
    boolean deleteFaultReport(Long id);
}

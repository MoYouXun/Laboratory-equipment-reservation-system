-- 故障报修表
CREATE TABLE IF NOT EXISTS fault_report (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '故障ID',
    device_id BIGINT NOT NULL COMMENT '设备ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    fault_type VARCHAR(50) COMMENT '故障类型',
    fault_desc TEXT COMMENT '故障描述',
    fault_images JSON COMMENT '故障图片（JSON数组）',
    status VARCHAR(20) DEFAULT 'PENDING' COMMENT '状态：PENDING-待处理, PROCESSING-处理中, COMPLETED-已完成',
    handler_id BIGINT COMMENT '处理人ID',
    handle_time DATETIME COMMENT '接单时间',
    complete_time DATETIME COMMENT '完成时间',
    handle_remark TEXT COMMENT '处理说明',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除标志',
    INDEX idx_device_id (device_id),
    INDEX idx_user_id (user_id),
    INDEX idx_status (status),
    INDEX idx_handler_id (handler_id)
) COMMENT '故障报修表';

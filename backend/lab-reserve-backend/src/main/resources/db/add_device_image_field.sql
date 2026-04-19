-- 添加设备图片字段
ALTER TABLE device ADD COLUMN image_url VARCHAR(500) DEFAULT NULL COMMENT '设备图片URL' AFTER description;

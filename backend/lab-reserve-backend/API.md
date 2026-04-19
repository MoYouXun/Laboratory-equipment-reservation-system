# 实验室设备预约系统 API文档

## 1. 数据库表关系ER图

```mermaid
erDiagram
    USER ||--o{ FAULT_REPORT : "提交"
    USER ||--o{ FAULT_REPORT : "处理"
    USER ||--o{ RESERVATION : "预约"
    USER ||--o{ USAGE_RECORD : "使用"
    DEVICE ||--o{ FAULT_REPORT : "故障"
    DEVICE ||--o{ RESERVATION : "被预约"
    DEVICE ||--o{ USAGE_RECORD : "被使用"
    RESERVATION ||--o{ USAGE_RECORD : "产生使用记录"
    
    USER {
        BIGINT id PK "用户ID"
        VARCHAR(50) username "用户名"
        VARCHAR(255) password "密码"
        VARCHAR(50) real_name "真实姓名"
        VARCHAR(20) role "角色"
        VARCHAR(100) email "邮箱"
        VARCHAR(20) phone "手机号"
        DATETIME create_time "创建时间"
        DATETIME update_time "更新时间"
        INT deleted "删除标记"
    }
    
    DEVICE {
        BIGINT id PK "设备ID"
        VARCHAR(100) name "设备名称"
        VARCHAR(100) model "设备型号"
        VARCHAR(50) category "设备类别"
        VARCHAR(100) location "设备位置"
        VARCHAR(20) status "设备状态"
        TEXT description "设备描述"
        VARCHAR(255) image_url "设备图片URL"
        DATE purchase_date "购买日期"
        DATETIME create_time "创建时间"
        DATETIME update_time "更新时间"
        INT deleted "删除标记"
    }
    
    FAULT_REPORT {
        BIGINT id PK "故障报告ID"
        BIGINT device_id FK "设备ID"
        BIGINT user_id FK "报告人ID"
        VARCHAR(50) fault_type "故障类型"
        TEXT fault_desc "故障描述"
        TEXT fault_images "故障图片"
        VARCHAR(20) status "处理状态"
        BIGINT handler_id FK "处理人ID"
        DATETIME handle_time "处理时间"
        DATETIME complete_time "完成时间"
        TEXT handle_remark "处理备注"
        DATETIME create_time "创建时间"
        DATETIME update_time "更新时间"
        INT deleted "删除标记"
    }
    
    RESERVATION {
        BIGINT id PK "预约ID"
        BIGINT user_id FK "用户ID"
        BIGINT device_id FK "设备ID"
        DATETIME start_time "开始时间"
        DATETIME end_time "结束时间"
        VARCHAR(20) status "预约状态"
        VARCHAR(255) purpose "预约用途"
        TEXT remark "备注"
        DATETIME create_time "创建时间"
        DATETIME update_time "更新时间"
        INT deleted "删除标记"
    }
    
    USAGE_RECORD {
        BIGINT id PK "使用记录ID"
        BIGINT reservation_id FK "预约ID"
        BIGINT device_id FK "设备ID"
        BIGINT user_id FK "用户ID"
        DATETIME start_time "开始使用时间"
        DATETIME end_time "结束使用时间"
        INT duration "使用时长"
        VARCHAR(20) status "使用状态"
        VARCHAR(255) purpose "使用用途"
        TEXT remark "备注"
        DATETIME create_time "创建时间"
        DATETIME update_time "更新时间"
        INT deleted "删除标记"
    }
```

## 2. API规范

### 2.1 协议
- HTTP/HTTPS

### 2.2 数据格式
- 请求格式：JSON
- 响应格式：JSON

### 2.3 编码
- UTF-8

### 2.4 认证方式
- JWT Token认证
- 请求头：`Authorization: Bearer {token}`

### 2.5 响应格式
```json
{
  "code": 200,              // 响应码，200表示成功，其他表示失败
  "message": "操作成功",     // 响应消息
  "data": null              // 响应数据，根据接口不同返回不同类型
}
```

## 3. 接口列表

| 接口编号 | 接口名称 | 请求方式 | 接口地址 | 功能描述 | 优先级 |
|----------|----------|----------|----------|----------|--------|
| 1 | 用户登录 | POST | /user/login | 用户登录获取Token | 高 |
| 2 | 获取用户信息 | GET | /user/info | 获取当前登录用户信息 | 高 |
| 3 | 用户注册 | POST | /user/register | 注册新用户 | 中 |
| 4 | 更新用户信息 | PUT | /user/{id} | 更新用户信息 | 中 |
| 5 | 更新密码 | PUT | /user/{id}/password | 更新用户密码 | 中 |
| 6 | 获取用户列表 | GET | /user/list | 获取用户列表（分页） | 低 |
| 7 | 删除用户 | DELETE | /user/{id} | 删除用户 | 低 |
| 8 | 获取设备列表 | GET | /device/list | 获取设备列表（分页） | 高 |
| 9 | 获取设备详情 | GET | /device/{id} | 获取设备详情 | 高 |
| 10 | 创建设备 | POST | /device | 创建新设备 | 中 |
| 11 | 更新设备 | PUT | /device/{id} | 更新设备信息 | 中 |
| 12 | 删除设备 | DELETE | /device/{id} | 删除设备 | 低 |
| 13 | 更新设备状态 | PUT | /device/{id}/status | 更新设备状态 | 中 |
| 14 | 获取设备状态列表 | GET | /device/status/list | 获取设备状态枚举 | 低 |
| 15 | 获取预约列表 | GET | /reservation/list | 获取预约列表（分页） | 高 |
| 16 | 获取预约详情 | GET | /reservation/{id} | 获取预约详情 | 高 |
| 17 | 创建预约 | POST | /reservation | 创建新预约 | 高 |
| 18 | 审核预约 | PUT | /reservation/{id}/approve | 审核预约（通过/拒绝） | 中 |
| 19 | 取消预约 | PUT | /reservation/{id}/cancel | 取消预约 | 中 |
| 20 | 完成预约 | PUT | /reservation/{id}/complete | 完成预约 | 中 |
| 21 | 删除预约 | DELETE | /reservation/{id} | 删除预约 | 低 |
| 22 | 获取预约状态列表 | GET | /reservation/status/list | 获取预约状态枚举 | 低 |
| 23 | 检查预约冲突 | POST | /reservation/check-conflict | 检查预约时间冲突 | 中 |
| 24 | 自动完成过期预约 | POST | /reservation/auto-complete-expired | 自动完成过期预约 | 低 |
| 25 | 获取冲突预约 | GET | /reservation/conflict | 获取冲突的预约列表 | 低 |
| 26 | 批量审核预约 | POST | /reservation/batch-approve | 批量审核预约 | 低 |
| 27 | 获取使用记录列表 | GET | /usage-record/list | 获取使用记录列表（分页） | 中 |
| 28 | 获取使用记录详情 | GET | /usage-record/{id} | 获取使用记录详情 | 中 |
| 29 | 创建使用记录 | POST | /usage-record | 创建使用记录 | 中 |
| 30 | 完成使用记录 | PUT | /usage-record/{id}/complete | 完成使用记录 | 中 |
| 31 | 删除使用记录 | DELETE | /usage-record/{id} | 删除使用记录 | 低 |
| 32 | 获取故障报告列表 | GET | /fault-report/list | 获取故障报告列表（分页） | 中 |
| 33 | 获取故障报告详情 | GET | /fault-report/{id} | 获取故障报告详情 | 中 |
| 34 | 创建故障报告 | POST | /fault-report | 创建故障报告 | 中 |
| 35 | 接受故障报告 | PUT | /fault-report/{id}/accept | 接受故障报告 | 中 |
| 36 | 处理故障报告 | PUT | /fault-report/{id}/handle | 处理故障报告 | 中 |
| 37 | 删除故障报告 | DELETE | /fault-report/{id} | 删除故障报告 | 低 |

## 4. 接口详细示例

### 4.1 用户登录

| 接口信息 | 内容 |
|----------|------|
| 请求URL | /user/login |
| 请求方式 | POST |
| 请求头 | Content-Type: application/json |
| 请求参数 | `{"username": "admin", "password": "123456"}` |
| 响应示例 | `{"code": 200, "message": "操作成功", "data": {"token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...", "userId": 1, "username": "admin", "realName": "管理员", "role": "ADMIN"}}` |
| 权限要求 | 无 |

### 4.2 创建设备

| 接口信息 | 内容 |
|----------|------|
| 请求URL | /device |
| 请求方式 | POST |
| 请求头 | Content-Type: application/json<br>Authorization: Bearer {token} |
| 请求参数 | `{"name": "测试设备", "model": "Model-X", "category": "电子设备", "location": "实验室101", "status": "AVAILABLE", "description": "这是一台测试设备", "purchaseDate": "2023-01-01"}` |
| 响应示例 | `{"code": 200, "message": "设备创建成功", "data": {"id": 1, "name": "测试设备", "model": "Model-X", "category": "电子设备", "location": "实验室101", "status": "AVAILABLE", "description": "这是一台测试设备", "purchaseDate": "2023-01-01", "createTime": "2023-01-01T00:00:00", "updateTime": "2023-01-01T00:00:00", "deleted": 0}}` |
| 权限要求 | ADMIN |

### 4.3 创建预约

| 接口信息 | 内容 |
|----------|------|
| 请求URL | /reservation |
| 请求方式 | POST |
| 请求头 | Content-Type: application/json<br>Authorization: Bearer {token} |
| 请求参数 | `{"deviceId": 1, "startTime": "2023-01-01T09:00:00", "endTime": "2023-01-01T11:00:00", "purpose": "测试使用", "remark": "无"}` |
| 响应示例 | `{"code": 200, "message": "预约创建成功", "data": {"id": 1, "userId": 1, "deviceId": 1, "startTime": "2023-01-01T09:00:00", "endTime": "2023-01-01T11:00:00", "status": "PENDING", "purpose": "测试使用", "remark": "无", "createTime": "2023-01-01T00:00:00", "updateTime": "2023-01-01T00:00:00", "deleted": 0}}` |
| 权限要求 | ADMIN, USER |

### 4.4 创建故障报告

| 接口信息 | 内容 |
|----------|------|
| 请求URL | /fault-report |
| 请求方式 | POST |
| 请求头 | Content-Type: application/json<br>Authorization: Bearer {token} |
| 请求参数 | `{"deviceId": 1, "faultType": "硬件故障", "faultDesc": "设备无法开机", "faultImages": "http://example.com/image1.jpg,http://example.com/image2.jpg"}` |
| 响应示例 | `{"code": 200, "message": "故障报修创建成功", "data": {"id": 1, "deviceId": 1, "userId": 1, "faultType": "硬件故障", "faultDesc": "设备无法开机", "faultImages": "http://example.com/image1.jpg,http://example.com/image2.jpg", "status": "PENDING", "createTime": "2023-01-01T00:00:00", "updateTime": "2023-01-01T00:00:00", "deleted": 0}}` |
| 权限要求 | ADMIN, USER |

### 4.5 创建使用记录

| 接口信息 | 内容 |
|----------|------|
| 请求URL | /usage-record |
| 请求方式 | POST |
| 请求头 | Content-Type: application/json<br>Authorization: Bearer {token} |
| 请求参数 | `{"reservationId": 1, "deviceId": 1, "startTime": "2023-01-01T09:00:00", "purpose": "测试使用"}` |
| 响应示例 | `{"code": 200, "message": "使用记录创建成功", "data": {"id": 1, "reservationId": 1, "deviceId": 1, "userId": 1, "startTime": "2023-01-01T09:00:00", "status": "IN_USE", "purpose": "测试使用", "createTime": "2023-01-01T00:00:00", "updateTime": "2023-01-01T00:00:00", "deleted": 0}}` |
| 权限要求 | ADMIN, USER |
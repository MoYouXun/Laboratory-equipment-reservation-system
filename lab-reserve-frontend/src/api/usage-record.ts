import request from './request'

export interface UsageRecord {
  id: number
  reservationId: number
  deviceId: number
  deviceName: string
  userId: number
  startTime: string
  endTime: string
  duration: number
  status: string
  statusDesc: string
  remark: string
  createTime: string
  updateTime: string
}

export interface UsageRecordDTO {
  reservationId: number
  remark: string
}

export const getUsageRecordList = (params: any) => {
  return request({
    url: '/usage-record/list',
    method: 'get',
    params
  })
}

export const getUsageRecordById = (id: number) => {
  return request({
    url: `/usage-record/${id}`,
    method: 'get'
  })
}

export const createUsageRecord = (data: UsageRecordDTO) => {
  return request({
    url: '/usage-record',
    method: 'post',
    data
  })
}

export const endUsageRecord = (id: number) => {
  return request({
    url: `/usage-record/${id}/end`,
    method: 'put'
  })
}

export const deleteUsageRecord = (id: number) => {
  return request({
    url: `/usage-record/${id}`,
    method: 'delete'
  })
}

export const getUsageRecordStatusList = () => {
  return request({
    url: '/usage-record/status-list',
    method: 'get'
  })
}

import request from './request'

export interface FaultReport {
  id: number
  deviceId: number
  deviceName: string
  userId: number
  userName: string
  faultType: string
  faultDesc: string
  faultImages: string
  status: string
  statusDesc: string
  handlerId: number
  handlerName: string
  handleTime: string
  completeTime: string
  handleRemark: string
  createTime: string
  updateTime: string
}

export interface FaultReportDTO {
  userId: number
  deviceId: number
  faultType: string
  faultDesc: string
  faultImages: string[]
}

export const getFaultReportList = (params: any) => {
  return request({
    url: '/fault-report/list',
    method: 'get',
    params
  })
}

export const getFaultReportById = (id: number) => {
  return request({
    url: `/fault-report/${id}`,
    method: 'get'
  })
}

export const createFaultReport = (data: FaultReportDTO) => {
  return request({
    url: '/fault-report',
    method: 'post',
    data
  })
}

export const acceptFaultReport = (id: number, handlerId: number) => {
  return request({
    url: `/fault-report/${id}/accept`,
    method: 'put',
    params: { handlerId }
  })
}

export const handleFaultReport = (id: number, handleRemark: string) => {
  return request({
    url: `/fault-report/${id}/handle`,
    method: 'put',
    params: { handleRemark }
  })
}

export const deleteFaultReport = (id: number) => {
  return request({
    url: `/fault-report/${id}`,
    method: 'delete'
  })
}
